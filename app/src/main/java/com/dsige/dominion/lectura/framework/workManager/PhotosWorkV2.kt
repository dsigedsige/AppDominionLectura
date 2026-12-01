package com.dsige.dominion.lectura.framework.workManager

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import androidx.work.rxjava3.RxWorker
import com.dsige.dominion.lectura.data.local.entity.EstadoEnvioFoto
import com.dsige.dominion.lectura.data.local.entity.Photo
import com.dsige.dominion.lectura.data.remote.model.RespuestaFoto
import com.dsige.dominion.lectura.domain.repository.AppRepository
import com.dsige.dominion.lectura.helper.Util
import com.google.gson.Gson
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Single
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.HttpException
import java.io.File
import javax.inject.Inject
import javax.inject.Provider

class PhotosWorkV2 @Inject constructor(
    context: Context,
    params: WorkerParameters,
    private val repository: AppRepository
) : RxWorker(context, params) {

    companion object {
        const val WORK_NAME = "Photos-Work-V2"
        private const val MAX_CONCURRENCIA = 2
        private const val MAX_INTENTOS = 10
        private val CODIGOS_BLOQUEABLES = setOf(
            "EXTENSION_NO_PERMITIDA", "ARCHIVO_VACIO", "ARCHIVO_DEMASIADO_GRANDE",
            "ARCHIVO_INVALIDO", "NOMBRE_DUPLICADO"
        )
    }

    override fun createWork(): Single<Result> {
        return repository.resetEnviandoAPendiente()         // Paso 0: recuperar crashes
            .andThen(repository.getPhotosPendientesEnvio())
            .firstOrError()
            .flatMap { photos ->
                val envioStep = if (photos.isEmpty()) {
                    Completable.complete()
                } else {
                    Observable.fromIterable(photos)
                        .flatMap({ enviarFoto(it) }, MAX_CONCURRENCIA)
                        .ignoreElements()
                }

                envioStep
                    .andThen(runConciliacion())              // Paso 2: verificar con servidor
                    .andThen(limpiarConfirmadas())           // Paso 3: borrar archivos locales
                    .andThen(repository.countPhotosPendientesEnvio())
                    .map { count -> if (count > 0) Result.retry() else Result.success() }
            }
            .onErrorReturn { Result.retry() }
    }

    // ---------------------------------------------------------------------------
    // Envío individual
    // ---------------------------------------------------------------------------

    private fun enviarFoto(photo: Photo): Observable<Unit> {
        val file = File(Util.getFolder(applicationContext), photo.rutaFoto)

        if (!file.exists()) {
            return repository.updateFotoBloqueada(photo.iD_Foto, "Archivo no encontrado")
                .andThen(Observable.empty())
        }

        if (photo.intentos >= MAX_INTENTOS) {
            return repository.updateFotoBloqueada(
                photo.iD_Foto, "Límite de intentos alcanzado (${photo.intentos})"
            ).andThen(Observable.empty())
        }

        val prepararHash: Completable = if (photo.hash.isNullOrEmpty()) {
            Completable.fromAction {
                val (hash, tamano) = Util.calcularHashYTamano(file.absolutePath)
                photo.hash = hash
                photo.tamanoBytes = tamano
            }.andThen(Completable.defer {
                // defer: photo.hash!! evaluado después de que fromAction lo asigna
                repository.updateFotoHashYTamano(photo.iD_Foto, photo.hash!!, photo.tamanoBytes)
            })
        } else {
            Completable.complete()
        }

        return prepararHash
            .andThen(repository.updateEstadoEnvio(photo.iD_Foto, EstadoEnvioFoto.ENVIANDO))
            .andThen(Observable.defer {
                // defer: buildMultipart (y getOperarioIdTask) evaluados en hilo IO, después de prepararHash
                repository.sendPhotoV2(buildMultipart(file, photo))
            })
            .firstOrError()
            .flatMapCompletable { respuesta ->
                if (respuesta.ok && respuesta.hash == photo.hash) {
                    repository.updateFotoConfirmada(photo.iD_Foto, Util.getFechaActual())
                } else {
                    repository.updateFotoError(
                        photo.iD_Foto,
                        "Hash no coincide: enviado=${photo.hash}, recibido=${respuesta.hash}"
                    )
                }
            }
            .onErrorResumeNext { e: Throwable ->
                manejarErrorEnvio(photo.iD_Foto, e)
            }
            .andThen(Observable.just(Unit))
            .onErrorReturn { Unit }
    }

    private fun buildMultipart(file: File, photo: Photo): RequestBody {
        val operarioId = repository.getOperarioIdTask()
        return MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file", file.name,
                RequestBody.create(MediaType.parse("multipart/form-data"), file)
            )
            .addFormDataPart("suministroId", photo.iD_Suministro.toString())
            .addFormDataPart("operarioId", operarioId.toString())
            .addFormDataPart("hash", photo.hash ?: "")
            .addFormDataPart("tamano", photo.tamanoBytes.toString())
            .build()
    }

    private fun manejarErrorEnvio(fotoId: Int, e: Throwable): Completable {
        if (e is HttpException) {
            val codigo = parsearCodigo(e)
            if (codigo != null && codigo in CODIGOS_BLOQUEABLES) {
                return repository.updateFotoBloqueada(fotoId, "HTTP ${e.code()} $codigo")
            }
            return repository.updateFotoError(fotoId, "HTTP ${e.code()}: ${e.message()}")
        }
        return repository.updateFotoError(fotoId, e.message ?: "Error desconocido")
    }

    private fun parsearCodigo(e: HttpException): String? = try {
        val body = e.response()?.errorBody()?.string() ?: ""
        Gson().fromJson(body, RespuestaFoto::class.java).codigo
    } catch (_: Exception) { null }

    // ---------------------------------------------------------------------------
    // Conciliación
    // ---------------------------------------------------------------------------

    private fun runConciliacion(): Completable {
        return repository.getSuministrosConFotosConfirmadas()
            .firstOrError()
            .flatMapCompletable { suministros ->
                Observable.fromIterable(suministros)
                    .flatMapCompletable { conciliarSuministro(it) }
            }
            .onErrorComplete() // si el servidor no responde, no es fatal
    }

    private fun limpiarConfirmadas(): Completable =
        repository.limpiarFotosConfirmadas(applicationContext)
            .onErrorComplete()

    private fun conciliarSuministro(suministroId: Int): Completable {
        return repository.getFotosRecibidasPorServidor(suministroId)
            .firstOrError()
            .flatMapCompletable { fotosEnServidor ->
                // Clave: nombre+hash — mismo nombre con hash distinto cuenta como no confirmada
                val confirmadas = fotosEnServidor.associate { it.nombre to it.hash }

                repository.getPhotosConfirmadasBySuministro(suministroId)
                    .firstOrError()
                    .flatMapCompletable { fotosLocales ->
                        Observable.fromIterable(fotosLocales)
                            .filter { foto ->
                                val hashServidor = confirmadas[foto.rutaFoto]
                                hashServidor == null || hashServidor != foto.hash
                            }
                            .flatMapCompletable { foto ->
                                repository.remarcarFotoComoPendiente(foto.iD_Foto)
                            }
                    }
            }
            .onErrorComplete()
    }

    // ---------------------------------------------------------------------------
    // Factory
    // ---------------------------------------------------------------------------

    class Factory @Inject constructor(private val repository: Provider<AppRepository>) :
        ChildWorkerFactory {
        override fun create(appContext: Context, params: WorkerParameters): ListenableWorker {
            return PhotosWorkV2(appContext, params, repository.get())
        }
    }
}

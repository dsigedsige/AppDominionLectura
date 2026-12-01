package com.dsige.dominion.lectura.framework.workManager

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import androidx.work.rxjava3.RxWorker
import com.dsige.dominion.lectura.data.local.entity.EstadoEnvioFoto
import com.dsige.dominion.lectura.data.local.entity.Photo
import com.dsige.dominion.lectura.domain.repository.AppRepository
import com.dsige.dominion.lectura.helper.Util
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.Single
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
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
            return repository.updateFotoError(photo.iD_Foto, "Archivo no encontrado")
                .andThen(Observable.empty())
        }

        return repository.updateEstadoEnvio(photo.iD_Foto, EstadoEnvioFoto.ENVIANDO)
            .andThen(repository.sendPhotoV2(buildMultipart(file, photo)))
            .firstOrError()
            .flatMapCompletable {
                repository.updateFotoConfirmada(photo.iD_Foto, Util.getFechaActual())
            }
            .onErrorResumeNext { e: Throwable ->
                repository.updateFotoError(photo.iD_Foto, e.message ?: "Error desconocido")
            }
            .andThen(Observable.just(Unit))
            .onErrorReturn { Unit }
    }

    private fun buildMultipart(file: File, photo: Photo): RequestBody {
        return MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "files", file.name,
                RequestBody.create(MediaType.parse("multipart/form-data"), file)
            )
            .addFormDataPart("hash", photo.hash ?: "")
            .addFormDataPart("tamano", photo.tamanoBytes.toString())
            .addFormDataPart("suministroId", photo.iD_Suministro.toString())
            .build()
    }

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
                val nombresEnServidor = fotosEnServidor.map { it.nombre }.toHashSet()

                repository.getPhotosConfirmadasBySuministro(suministroId)
                    .firstOrError()
                    .flatMapCompletable { fotosLocales ->
                        Observable.fromIterable(fotosLocales)
                            .filter { foto -> foto.rutaFoto !in nombresEnServidor }
                            .flatMapCompletable { foto ->
                                repository.remarcarFotoComoPendiente(foto.iD_Foto)
                            }
                    }
            }
            .onErrorComplete() // si falla la conciliación de este suministro, continuar con los demás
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

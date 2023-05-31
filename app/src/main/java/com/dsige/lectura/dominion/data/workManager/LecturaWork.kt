package com.dsige.lectura.dominion.data.workManager

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.dsige.lectura.dominion.data.local.repository.AppRepository
import com.dsige.lectura.dominion.helper.Mensaje
import com.dsige.lectura.dominion.helper.Util
import com.google.gson.Gson
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Provider

class LecturaWork @Inject
internal constructor(
    val context: Context, workerParams: WorkerParameters, private val roomRepository: AppRepository
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        sendFiles(context)
        return Result.success()
    }

    class Factory @Inject constructor(private val repository: Provider<AppRepository>) :
        ChildWorkerFactory {
        override fun create(appContext: Context, params: WorkerParameters): ListenableWorker {
            return LecturaWork(appContext, params, repository.get())
        }
    }

    private fun sendFiles(context: Context) {
        GlobalScope.launch {
            try {
                val files = roomRepository.getPhotoTaskFiles(context)
                val filesTasks = files.map { a ->
                    async {
                        val b = MultipartBody.Builder()
                        b.setType(MultipartBody.FORM)
                        val file = File(Util.getFolder(context), a.rutaFoto)
                        if (file.exists()) {
                            b.addFormDataPart(
                                "files", file.name,
                                RequestBody.create(
                                    MediaType.parse("multipart/form-data"), file
                                )
                            )
                        }
                        val body = b.build()
                        try {
                            roomRepository.sendPhotos(body)
                        } catch (ignored: Exception) {

                        }
                    }
                }
                filesTasks.awaitAll()
                sendSuministro()
            } catch (ignored: Exception) {

            }
        }
    }

    private fun sendSuministro() {
        GlobalScope.launch {
            try {
                val a = roomRepository.getRegistrosLecturasTask()
                val json = Gson().toJson(a)
                val body =
                    RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json)
                val t = roomRepository.sendRegistro(body)
                updateEnableRegistro(t)
            } catch (ignored: Exception) {

            }
        }
    }

    private fun updateEnableRegistro(t: Mensaje) {
        GlobalScope.launch {
            try {
                roomRepository.updateEnableRegistro(t)
            } catch (ignored: Exception) {

            }
        }
    }
}
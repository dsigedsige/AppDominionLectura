package com.dsige.lectura.dominion.data.workManager

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.dsige.lectura.dominion.data.local.repository.AppRepository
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

class PhotosWork @Inject
internal constructor(
    val context: Context, workerParams: WorkerParameters, private val roomRepository: AppRepository
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        sendPhoto(context)
        return Result.success()
    }

    class Factory @Inject constructor(private val repository: Provider<AppRepository>) :
        ChildWorkerFactory {
        override fun create(appContext: Context, params: WorkerParameters): ListenableWorker {
            return PhotosWork(appContext, params, repository.get())
        }
    }

    private fun sendPhoto(context: Context) {
        GlobalScope.launch {
            try {
                val photos = roomRepository.getAllPhotos(context)
                val photosTasks = photos.map { i ->
                    async {
                        val b = MultipartBody.Builder()
                        b.setType(MultipartBody.FORM)
                        val file = File(i)
                        if (file.exists()) {
                            b.addFormDataPart(
                                "files",
                                file.name,
                                RequestBody.create(MediaType.parse("multipart/form-data"), file)
                            )
                        }
                        try {
                            roomRepository.sendPhotos(b.build())
                        } catch (ignored: Exception) {

                        }
                    }
                }
                photosTasks.awaitAll()
            } catch (ignored: Exception) {
            }
        }
    }
}
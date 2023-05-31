package com.dsige.lectura.dominion.data.viewModel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.dsige.lectura.dominion.data.local.model.Photo
import com.dsige.lectura.dominion.data.local.model.Registro
import com.dsige.lectura.dominion.data.local.repository.AppRepository
import com.dsige.lectura.dominion.helper.Mensaje
import com.dsige.lectura.dominion.helper.Util
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.HttpException
import java.io.File
import javax.inject.Inject

@HiltViewModel
class SendViewModel @Inject constructor(private val roomRepository: AppRepository) : ViewModel() {

    val mensajeError = MutableLiveData<String>()
    val mensajeSuccess = MutableLiveData<String>()
    private val job = Job()
    private val coroutineScope = CoroutineScope(Dispatchers.Main + job)

    fun setError(s: String) {
        mensajeError.value = s
    }

    fun sendPhoto(context: Context) {
       coroutineScope.launch {
           try {
               val photos = roomRepository.getAllBackupPhotos(context)
               val photosTasks = photos.map {i ->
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
                       val body = b.build()
                       try{
                           roomRepository.sendPhotos(body)
                       } catch (e: Exception) {
                           mensajeError.postValue(e.localizedMessage)
                       }
                   }
               }
               photosTasks.awaitAll()
               mensajeSuccess.postValue("Fotos Enviados")
           } catch (e: Exception){
               mensajeError.postValue(e.localizedMessage)
           }
       }
    }

    fun sendFiles(context: Context) {
        coroutineScope.launch {
            try {
                val files = roomRepository.getPhotoTaskFiles(context)
                val filesTasks = files.map {a ->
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
                        } catch (e: Exception) {
                            mensajeError.postValue(e.localizedMessage)
                        }
                    }
                }
                filesTasks.awaitAll()
                mensajeSuccess.value = "Ok"
            } catch (e: Exception) {
                if (e is HttpException) {
                    mensajeError.postValue(e.message())
                } else {
                    mensajeError.postValue(e.message)
                }
            }
        }
    }

    fun sendSuministro() {
        coroutineScope.launch {
            try {
                val register = roomRepository.getRegistrosTask()
                val registerTasks = register.map { a ->
                    async {
                        val json = Gson().toJson(a)
                        val body =
                            RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json)
                        try {
                            val m = roomRepository.sendRegistro(body)
                            updateEnableRegistro(m)
                        } catch (e: Exception) {
                            mensajeError.postValue(e.localizedMessage)
                        }
                    }
                }
                registerTasks.awaitAll()
                mensajeSuccess.value = "Registros Enviados"
            } catch (e: Exception) {
                mensajeError.postValue(e.localizedMessage)
            }
        }
    }

    private fun updateEnableRegistro(t: Mensaje) {
       coroutineScope.launch {
           try {
               roomRepository.updateEnableRegistro(t)
           } catch (ignored: Exception) {

           }
       }
    }

    fun getRegistros(): LiveData<List<Registro>> {
        return roomRepository.getRegistros()
    }

    fun getPhotos(): LiveData<List<Photo>> {
        return roomRepository.getPhotos()
    }

    override fun onCleared() {
        super.onCleared()
        job.cancel()
    }
}
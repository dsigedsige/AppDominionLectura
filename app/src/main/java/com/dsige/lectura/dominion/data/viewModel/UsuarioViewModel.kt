package com.dsige.lectura.dominion.data.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.dsige.lectura.dominion.data.local.model.Sync
import com.dsige.lectura.dominion.data.local.model.Usuario
import com.dsige.lectura.dominion.data.local.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsuarioViewModel @Inject constructor(private val roomRepository: AppRepository) : ViewModel() {

    val mensajeError = MutableLiveData<String>()
    val mensajeSuccess = MutableLiveData<String>()

    private val job = Job()
    private val coroutineScope = CoroutineScope(Dispatchers.Main + job)
    val user: LiveData<Usuario>
        get() = roomRepository.getUsuario()

    fun setError(s: String) {
        mensajeError.value = s
    }

    fun getLogin(usuario: String, pass: String, imei: String, version: String, token: String) {
        coroutineScope.launch {
            try {
                val user =  roomRepository.getUsuarioService(usuario, pass, imei, version, token)
                if (user.mensaje == "Pass") {
                    mensajeError.value = "Contraseña Incorrecta"
                } else {
                    insertUsuario(user, version)
                }
            } catch (e: Exception) {
                mensajeError.value = e.localizedMessage
            }
        }
    }

    fun insertUsuario(u: Usuario, v: String) {
        coroutineScope.launch {
            try{
                roomRepository.insertUsuario(u)
                sync(u.iD_Operario, v)
            } catch (e: Exception) {
                mensajeError.value = e.toString()
            }
        }
    }

    fun logout() {
        coroutineScope.launch {
            try {
                roomRepository.deleteSesion()
                mensajeSuccess.value = "Close"
            } catch (e: Exception){
                mensajeError.value = e.toString()
            }
        }
    }

    fun sync(u: Int, v: String) {
        coroutineScope.launch {
            try {
                roomRepository.getRegistrosTask()
                mensajeError.value = "Antes de sincronizar asegurate de enviar tus registros"
            } catch (e: Exception) {
                try {
                    val sync = roomRepository.getSync(u, v)
                    roomRepository.deleteSync()
                    insertSync(sync)
                } catch (e: Exception) {
                    mensajeError.postValue(e.localizedMessage)
                }

            }
        }

    }

    private fun insertSync(p: Sync) {
        coroutineScope.launch {
            try {
                roomRepository.saveSync(p)
                mensajeSuccess.value = "Sincronización Completa"
            } catch (ignored:Exception) {

            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        job.cancel()
    }
}
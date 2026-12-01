package com.dsige.dominion.lectura.presentation.viewModel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.dsige.dominion.lectura.data.local.entity.Registro
import com.dsige.dominion.lectura.data.local.entity.Sync
import com.dsige.dominion.lectura.data.local.entity.Usuario
import com.dsige.dominion.lectura.domain.repository.AppRepository
import com.dsige.dominion.lectura.helper.Constants.Services.TOKEN
import com.dsige.dominion.lectura.helper.Constants.Services.TOKEN_PREFS
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.CompletableObserver
import io.reactivex.rxjava3.core.Observer
import io.reactivex.rxjava3.disposables.Disposable
import io.reactivex.rxjava3.schedulers.Schedulers
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class UsuarioViewModel @Inject constructor(private val roomRepository: AppRepository) : ViewModel() {

    val mensajeError = MutableLiveData<String>()
    val mensajeSuccess = MutableLiveData<String>()

    val user: LiveData<Usuario>
        get() = roomRepository.getUsuario()

    val fotosPendientes: LiveData<Int>
        get() = roomRepository.countPhotosPendientesLiveData()

    fun setError(s: String) {
        mensajeError.value = s
    }

    fun getLogin(usuario: String, pass: String, imei: String, version: String, token: String) {
        roomRepository.getUsuarioService(usuario, pass, imei, version, token)
            .delay(1000, TimeUnit.MILLISECONDS)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : Observer<Usuario> {
                override fun onComplete() {}
                override fun onSubscribe(d: Disposable) {}
                override fun onNext(usuario: Usuario) {
                    if (usuario.mensaje == "Pass") {
                        mensajeError.value = "Contraseña Incorrecta"
                    } else {
                        insertUsuario(usuario, version)
                    }
                }

                override fun onError(t: Throwable) {
                    mensajeError.value = t.localizedMessage
                }
            })
    }

    fun insertUsuario(u: Usuario, v: String) {
        roomRepository.insertUsuario(u)
            .delay(3, TimeUnit.SECONDS)
            .subscribeOn(Schedulers.computation())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : CompletableObserver {
                override fun onSubscribe(d: Disposable) {}
                override fun onComplete() {
                    sync(u.iD_Operario, v)
                }

                override fun onError(e: Throwable) {
                    mensajeError.value = e.toString()
                }
            })
    }

    fun logout() {
        roomRepository.deleteSesion()
            .delay(2, TimeUnit.SECONDS)
            .subscribeOn(Schedulers.computation())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : CompletableObserver {
                override fun onSubscribe(d: Disposable) {}
                override fun onComplete() {
                    mensajeSuccess.value = "Close"
                }

                override fun onError(e: Throwable) {
                    mensajeError.value = e.toString()
                }
            })
    }

    fun sync(u: Int, v: String) {
        roomRepository.getRegistrosTask()
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : Observer<List<Registro>> {
                override fun onSubscribe(d: Disposable) {}
                override fun onComplete() {}
                override fun onNext(t: List<Registro>) {
                    mensajeError.value = "Antes de sincronizar asegurate de enviar tus registros"
                }

                override fun onError(e: Throwable) {
                    roomRepository.deleteSync()
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(object : CompletableObserver {
                            override fun onSubscribe(d: Disposable) {}
                            override fun onError(e: Throwable) {}
                            override fun onComplete() {
                                roomRepository.getSync(u, v)
                                    .subscribeOn(Schedulers.io())
                                    .observeOn(AndroidSchedulers.mainThread())
                                    .subscribe(object : Observer<Sync> {
                                        override fun onSubscribe(d: Disposable) {}
                                        override fun onComplete() {}
                                        override fun onNext(t: Sync) {
                                            insertSync(t)
                                        }

                                        override fun onError(e: Throwable) {
                                            mensajeError.postValue(e.localizedMessage)
                                        }
                                    })
                            }
                        })
                }
            })

    }

    private fun insertSync(p: Sync) {
        roomRepository.saveSync(p)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : CompletableObserver {
                override fun onSubscribe(d: Disposable) {}
                override fun onError(e: Throwable) {}
                override fun onComplete() {
                    mensajeSuccess.value = "Sincronización Completa"
                }
            })
    }

    fun registerToken(context: Context) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val newToken = task.result

                val sharedPreferences = context.getSharedPreferences(TOKEN_PREFS, Context.MODE_PRIVATE)
                val savedToken = sharedPreferences.getString(TOKEN, null)

                if (savedToken != newToken) {
                    sharedPreferences.edit().putString(TOKEN, newToken).apply()
                }
            }
        }
    }
}
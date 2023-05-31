package com.dsige.lectura.dominion.data.workManager

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.dsige.lectura.dominion.data.local.model.OperarioGps
import com.dsige.lectura.dominion.data.local.repository.AppRepository
import com.dsige.lectura.dominion.helper.Mensaje
import com.dsige.lectura.dominion.helper.Util
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Provider

class GpsWork @Inject
internal constructor(
    val context: Context, workerParams: WorkerParameters, private val roomRepository: AppRepository
) : Worker(context, workerParams) {

    @SuppressLint("MissingPermission")
    override fun doWork(): Result {
        LocationServices.getFusedLocationProviderClient(context)
            .lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) {
                    getUsuario(location)
                }
            }
        return Result.success()
    }

    class Factory @Inject constructor(private val repository: Provider<AppRepository>) :
        ChildWorkerFactory {
        override fun create(appContext: Context, params: WorkerParameters): ListenableWorker {
            return GpsWork(
                appContext,
                params,
                repository.get()
            )
        }
    }

    private fun getUsuario(l: Location) {
        GlobalScope.launch {
            try {
                val t = roomRepository.getUsuarioId()
                saveGps(
                    OperarioGps(
                        t,
                        l.latitude.toString(),
                        l.longitude.toString(),
                        "",
                        Util.getFechaActual(),
                        1
                    )
                )
            } catch (ignored: Exception){}
        }
    }

    private fun saveGps(e: OperarioGps) {
        GlobalScope.launch {
            try {
                roomRepository.insertGps(e)
                sendGps()
            } catch (ignored: Exception) {
            }
        }
    }

    private fun sendGps() {
        GlobalScope.launch {
            try {
                val toSend = roomRepository.getSendGps()
                val toSendTasks = toSend.map {a ->
                    async {
                        try{
                            val t = roomRepository.saveOperarioGps(a)
                            updateEnabledGps(t)
                        } catch (ignored: Exception) {}
                    }
                }
                toSendTasks.awaitAll()
            } catch (ignored: Exception) {

            }
        }
    }

    private fun updateEnabledGps(t: Mensaje) {
        GlobalScope.launch {
            try {
                roomRepository.updateEnabledGps(t)
            } catch (e: Exception) {

            }
        }
    }
}
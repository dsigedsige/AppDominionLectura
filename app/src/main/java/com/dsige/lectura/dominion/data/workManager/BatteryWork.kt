package com.dsige.lectura.dominion.data.workManager

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.LocationManager
import android.os.BatteryManager
import android.provider.Settings
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.dsige.lectura.dominion.data.local.model.OperarioBattery
import com.dsige.lectura.dominion.data.local.repository.AppRepository
import com.dsige.lectura.dominion.helper.Mensaje
import com.dsige.lectura.dominion.helper.Util
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Provider

class BatteryWork @Inject
internal constructor(
    val context: Context, workerParams: WorkerParameters, private val roomRepository: AppRepository
) : Worker(context, workerParams) {

    class Factory @Inject constructor(private val repository: Provider<AppRepository>) :
        ChildWorkerFactory {
        override fun create(appContext: Context, params: WorkerParameters): ListenableWorker {
            return BatteryWork(appContext, params, repository.get())
        }
    }

    private fun Context.isGPSEnabled() =
        (getSystemService(Context.LOCATION_SERVICE) as LocationManager).isProviderEnabled(
            LocationManager.GPS_PROVIDER
        )


    override fun doWork(): Result {
        getUsuario()
        return Result.success()
    }


    private fun getUsuario() {
        GlobalScope.launch {
            try {
                val userId = roomRepository.getUsuarioId()
                saveBattery(userId)
            } catch (ignored: Exception) {
            }
        }
    }


    private fun saveBattery(operarioId: Int) {
        val ifilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus: Intent = context.registerReceiver(null, ifilter)!!
        val level: Int = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val batteryPct: Int = level

        val gpsActivo = if (context.isGPSEnabled()) 1 else 0
        val modoAvion = if (Settings.System.getInt(
                context.contentResolver,
                Settings.Global.AIRPLANE_MODE_ON,
                0
            ) == 0
        ) 0 else 1


        val planDatos = if (Util.getMobileDataState(context)) 1 else 0

        saveBattery(
            OperarioBattery(
                operarioId, gpsActivo, batteryPct, Util.getFechaActual(), modoAvion, planDatos, 1
            )
        )
    }

    private fun saveBattery(e: OperarioBattery) {
        GlobalScope.launch {
            try {
                roomRepository.insertBattery(e)
                sendBattery()
            } catch (ignored: Exception) {

            }
        }
    }

    private fun sendBattery() {
        GlobalScope.launch {
            try {
                val toSend = roomRepository.getSendBattery()
                val toSendTasks = toSend.map { a ->
                    async {
                        try{
                            val m = roomRepository.saveOperarioBattery(a)
                            updateEnabledBattery(m)
                        } catch (ignored: Exception) {

                        }
                    }
                }
                toSendTasks.awaitAll()
            } catch (ignored: Exception) {
            }
        }
    }

    private fun updateEnabledBattery(t: Mensaje) {
        GlobalScope.launch {
            try {
                roomRepository.updateEnabledBattery(t)
            } catch (ignored: Exception) {
            }
        }
    }
}
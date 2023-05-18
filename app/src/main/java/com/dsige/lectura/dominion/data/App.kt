package com.dsige.lectura.dominion.data

import android.util.Log
import androidx.work.Configuration
import androidx.work.WorkManager
import com.dsige.lectura.dominion.data.components.DaggerApplicationComponent
import com.dsige.lectura.dominion.data.workManager.WorkManagerFactory
import dagger.android.AndroidInjector
import dagger.android.DaggerApplication
import io.reactivex.rxjava3.exceptions.UndeliverableException
import io.reactivex.rxjava3.plugins.RxJavaPlugins
import java.io.IOException
import java.util.concurrent.TimeoutException
import javax.inject.Inject
import kotlin.system.exitProcess

class App : DaggerApplication() {

    override fun onCreate() {
        super.onCreate()
        RxJavaPlugins.setErrorHandler { e ->
            if (e is UndeliverableException) {
                // Merely log undeliverable exceptions
                Log.e("API", e.toString())
            } else if (e is IOException) {
                Log.e("API", e.toString())
            } else if (e is TimeoutException) {
                Log.e("API", e.toString())
            } else {
                // Forward all others to current thread's uncaught exception handler
                Thread.currentThread().also { thread ->
                    thread.uncaughtExceptionHandler?.uncaughtException(thread, e)
                }
            }
        }
        Thread.setDefaultUncaughtExceptionHandler { paramThread, paramThrowable -> //Catch your exception
            // Without System.exit() this will not work.
            if (paramThrowable is UndeliverableException) {
                // Merely log undeliverable exceptions
                Log.e("API", paramThrowable.toString())
            } else if (paramThrowable is IOException) {
                Log.e("API", paramThrowable.toString())
            } else if (paramThrowable is TimeoutException) {
                Log.e("API", paramThrowable.toString())
            } else {
                exitProcess(2)
            }
        }
        configureWorkManager()
    }

    override fun applicationInjector(): AndroidInjector<out DaggerApplication> {
        return DaggerApplicationComponent
            .builder()
            .application(this)
            .build()
    }

    @Inject
    lateinit var daggerAwareWorkerFactory: WorkManagerFactory

    private fun configureWorkManager() {
        val config = Configuration.Builder()
            .setWorkerFactory(daggerAwareWorkerFactory)
            .build()
        WorkManager.initialize(this, config)
    }
}
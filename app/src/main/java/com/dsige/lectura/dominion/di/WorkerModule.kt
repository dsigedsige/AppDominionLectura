package com.dsige.lectura.dominion.di

import com.dsige.lectura.dominion.framework.workManager.ChildWorkerFactory
import com.dsige.lectura.dominion.framework.workManager.BatteryWork
import com.dsige.lectura.dominion.framework.workManager.GpsWork
import com.dsige.lectura.dominion.framework.workManager.LecturaWork
import com.dsige.lectura.dominion.framework.workManager.PhotosWork
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap

@Module
@InstallIn(SingletonComponent::class)
abstract class WorkerModule {

    @Binds
    @IntoMap
    @WorkerKey(GpsWork::class)
    abstract fun bindGpsWork(gpsWork: GpsWork.Factory): ChildWorkerFactory

    @Binds
    @IntoMap
    @WorkerKey(LecturaWork::class)
    abstract fun bindLecturaWork(lecturaWork: LecturaWork.Factory): ChildWorkerFactory

    @Binds
    @IntoMap
    @WorkerKey(BatteryWork::class)
    abstract fun bindBatteryWork(batteryWork: BatteryWork.Factory): ChildWorkerFactory

    @Binds
    @IntoMap
    @WorkerKey(PhotosWork::class)
    abstract fun bindPhotosWork(photosWork: PhotosWork.Factory): ChildWorkerFactory
}
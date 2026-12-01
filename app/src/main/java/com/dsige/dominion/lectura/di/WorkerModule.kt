package com.dsige.dominion.lectura.di

import com.dsige.dominion.lectura.framework.workManager.ChildWorkerFactory
import com.dsige.dominion.lectura.framework.workManager.BatteryWork
import com.dsige.dominion.lectura.framework.workManager.GpsWork
import com.dsige.dominion.lectura.framework.workManager.LecturaWork
import com.dsige.dominion.lectura.framework.workManager.PhotosWork
import com.dsige.dominion.lectura.framework.workManager.PhotosWorkV2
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

    @Binds
    @IntoMap
    @WorkerKey(PhotosWorkV2::class)
    abstract fun bindPhotosWorkV2(photosWorkV2: PhotosWorkV2.Factory): ChildWorkerFactory
}
package com.dsige.lectura.dominion.di

import com.dsige.lectura.dominion.data.local.AppDataBase
import com.dsige.lectura.dominion.data.remote.api.ApiService
import com.dsige.lectura.dominion.data.remote.api.FireStoreService
import com.dsige.lectura.dominion.data.repository.AppRepoImpl
import com.dsige.lectura.dominion.data.repository.NotifyRepositoryImpl
import com.dsige.lectura.dominion.domain.repository.AppRepository
import com.dsige.lectura.dominion.domain.repository.NotifyRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    fun provideRepository(apiService: ApiService, database: AppDataBase): AppRepository =
        AppRepoImpl(apiService, database)

    @Provides
    @Singleton
    fun provideNotifyRepository(
        firestoreService: FireStoreService
    ): NotifyRepository = NotifyRepositoryImpl(firestoreService)
}
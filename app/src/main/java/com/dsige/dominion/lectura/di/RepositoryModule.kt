package com.dsige.dominion.lectura.di

import com.dsige.dominion.lectura.data.local.AppDataBase
import com.dsige.dominion.lectura.data.remote.api.ApiService
import com.dsige.dominion.lectura.data.repository.AppRepoImpl
import com.dsige.dominion.lectura.domain.repository.AppRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    fun provideRepository(apiService: ApiService, database: AppDataBase): AppRepository =
        AppRepoImpl(apiService, database)
}
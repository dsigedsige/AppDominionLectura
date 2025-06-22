package com.dsige.lectura.dominion.di

import com.dsige.lectura.dominion.domain.repository.AppRepository
import com.dsige.lectura.dominion.domain.repository.NotifyRepository
import com.dsige.lectura.dominion.domain.usecase.DeleteNotifyUseCase
import com.dsige.lectura.dominion.domain.usecase.GetNotifyByIdUseCase
import com.dsige.lectura.dominion.domain.usecase.GetUserNameUseCase
import com.dsige.lectura.dominion.domain.usecase.InsertNotifyUseCase
import com.dsige.lectura.dominion.domain.usecase.ListenNotifyByStateUseCase
import com.dsige.lectura.dominion.domain.usecase.ListenNotifyBySuministroUseCase
import com.dsige.lectura.dominion.domain.usecase.ListenNotifyUseCase
import com.dsige.lectura.dominion.domain.usecase.NotifyUseCases
import com.dsige.lectura.dominion.domain.usecase.UpdateNotifyUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object UsesCaseModule {

    @Provides
    @Singleton
    fun provideNotifyUseCases(
        appRepository: AppRepository,
        notifyRepository: NotifyRepository
    ) = NotifyUseCases(
        getUserNameUseCase = GetUserNameUseCase(appRepository),
        insertNotifyUseCase = InsertNotifyUseCase(notifyRepository),
        listenNotifyUseCase = ListenNotifyUseCase(notifyRepository),
        updateNotifyUseCase = UpdateNotifyUseCase(notifyRepository),
        deleteNotifyUseCase = DeleteNotifyUseCase(notifyRepository),
        listenNotifyBySuministroUseCase = ListenNotifyBySuministroUseCase(notifyRepository),
        listenNotifyByStateUseCase = ListenNotifyByStateUseCase(notifyRepository),
        getNotifyByIdUseCase = GetNotifyByIdUseCase(notifyRepository),
    )
}
package com.dsige.dominion.lectura.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@InstallIn(SingletonComponent::class)
@Module
object UsesCaseModule {

//    @Provides
//    @Singleton
//    fun provideNotifyUseCases(
//        appRepository: AppRepository,
//        notifyRepository: NotifyRepository
//    ) = NotifyUseCases(
//        getUserNameUseCase = GetUserNameUseCase(appRepository),
//        insertNotifyUseCase = InsertNotifyUseCase(notifyRepository),
//        listenNotifyUseCase = ListenNotifyUseCase(notifyRepository),
//        updateNotifyUseCase = UpdateNotifyUseCase(notifyRepository),
//        deleteNotifyUseCase = DeleteNotifyUseCase(notifyRepository),
//        listenNotifyBySuministroUseCase = ListenNotifyBySuministroUseCase(notifyRepository),
//        listenNotifyByStateUseCase = ListenNotifyByStateUseCase(notifyRepository),
//        getNotifyByIdUseCase = GetNotifyByIdUseCase(notifyRepository),
//    )
}
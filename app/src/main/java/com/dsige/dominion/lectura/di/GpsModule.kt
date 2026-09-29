package com.dsige.dominion.lectura.di

import android.app.Application
import com.patloew.colocation.CoGeocoder
import com.patloew.colocation.CoLocation
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object GpsModule {

    @Provides
    @Singleton
    fun provideCoLocation(application: Application): CoLocation {
        return CoLocation.from(application.applicationContext)
    }


    @Provides
    @Singleton
    fun provideCoGeocoder(application: Application): CoGeocoder {
        return CoGeocoder.from(application.applicationContext)
    }
}
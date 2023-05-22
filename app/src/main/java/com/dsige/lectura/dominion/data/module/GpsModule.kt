package com.dsige.lectura.dominion.data.module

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
class GpsModule {

    @Provides
    @Singleton
    internal fun provideCoLocation(application: Application): CoLocation {
        return CoLocation.from(application.applicationContext)
    }


    @Provides
    @Singleton
    internal fun provideCoGeocoder(application: Application): CoGeocoder {
        return CoGeocoder.from(application.applicationContext)
    }
}
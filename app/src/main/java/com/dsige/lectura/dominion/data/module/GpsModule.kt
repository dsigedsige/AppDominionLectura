package com.dsige.lectura.dominion.data.module

import android.app.Application
import com.patloew.colocation.CoGeocoder
import com.patloew.colocation.CoLocation
import dagger.Module
import dagger.Provides

@Module
class GpsModule {

    @Provides
    internal fun provideCoLocation(application: Application): CoLocation {
        return CoLocation.from(application.applicationContext)
    }


    @Provides
    internal fun provideCoGeocoder(application: Application): CoGeocoder {
        return CoGeocoder.from(application.applicationContext)
    }
}
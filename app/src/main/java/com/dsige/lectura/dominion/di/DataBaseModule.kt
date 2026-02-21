package com.dsige.lectura.dominion.di

import android.app.Application
import androidx.room.Room
import com.dsige.lectura.dominion.data.local.AppDataBase
import com.dsige.lectura.dominion.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataBaseModule {

    @Provides
    @Singleton
    fun provideRoomDatabase(application: Application): AppDataBase {
        if (AppDataBase.INSTANCE == null) {
            synchronized(AppDataBase::class.java) {
                if (AppDataBase.INSTANCE == null) {
                    AppDataBase.INSTANCE = Room.databaseBuilder(
                        application.applicationContext,
                        AppDataBase::class.java, AppDataBase.DB_NAME
                    )
                        .fallbackToDestructiveMigration()
                        .build()
                }
            }
        }
        return AppDataBase.INSTANCE!!
    }

    @Provides
    @Singleton
    fun provideUsuarioDao(appDataBase: AppDataBase): UsuarioDao {
        return appDataBase.usuarioDao()
    }

    @Provides
    @Singleton
    fun provideServicioDao(appDataBase: AppDataBase): ServicioDao {
        return appDataBase.servicioDao()
    }

    @Provides
    @Singleton
    fun provideLecturaDao(appDataBase: AppDataBase): LecturaDao {
        return appDataBase.lecturaDao()
    }

    @Provides
    @Singleton
    fun provideCorteDao(appDataBase: AppDataBase): CorteDao {
        return appDataBase.corteDao()
    }

    @Provides
    @Singleton
    fun provideReconexionDao(appDataBase: AppDataBase): ReconexionDao {
        return appDataBase.reconexionDao()
    }

    @Provides
    @Singleton
    fun provideRegistroDao(appDataBase: AppDataBase): RegistroDao {
        return appDataBase.registroDao()
    }

    @Provides
    @Singleton
    fun providePhotoDao(appDataBase: AppDataBase): PhotoDao {
        return appDataBase.photoDao()
    }

    @Provides
    @Singleton
    fun provideMotivoDao(appDataBase: AppDataBase): MotivoDao {
        return appDataBase.motivoDao()
    }

    @Provides
    @Singleton
    fun provideDetalleGrupoDao(appDataBase: AppDataBase): DetalleGrupoDao {
        return appDataBase.detalleGrupoDao()
    }

    @Provides
    @Singleton
    fun provideGrandesClientesDao(appDataBase: AppDataBase): GrandesClientesDao {
        return appDataBase.grandesClientesDao()
    }

    @Provides
    @Singleton
    fun provideMarcaDao(appDataBase: AppDataBase): MarcaDao {
        return appDataBase.marcaDao()
    }

    @Provides
    @Singleton
    fun provideOperarioGpsDao(appDataBase: AppDataBase): OperarioGpsDao {
        return appDataBase.operarioGpsDao()
    }

    @Provides
    @Singleton
    fun provideOperarioBatteryGpsDao(appDataBase: AppDataBase): OperarioBatteryDao {
        return appDataBase.operarioBatteryDao()
    }
}
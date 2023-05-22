package com.dsige.lectura.dominion.data.module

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
class DataBaseModule {

    @Provides
    @Singleton
    internal fun provideRoomDatabase(application: Application): AppDataBase {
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
    internal fun provideUsuarioDao(appDataBase: AppDataBase): UsuarioDao {
        return appDataBase.usuarioDao()
    }

    @Provides
    @Singleton
    internal fun provideServicioDao(appDataBase: AppDataBase): ServicioDao {
        return appDataBase.servicioDao()
    }

    @Provides
    @Singleton
    internal fun provideLecturaDao(appDataBase: AppDataBase): LecturaDao {
        return appDataBase.lecturaDao()
    }

    @Provides
    @Singleton
    internal fun provideCorteDao(appDataBase: AppDataBase): CorteDao {
        return appDataBase.corteDao()
    }

    @Provides
    @Singleton
    internal fun provideReconexionDao(appDataBase: AppDataBase): ReconexionDao {
        return appDataBase.reconexionDao()
    }

    @Provides
    @Singleton
    internal fun provideRegistroDao(appDataBase: AppDataBase): RegistroDao {
        return appDataBase.registroDao()
    }

    @Provides
    @Singleton
    internal fun providePhotoDao(appDataBase: AppDataBase): PhotoDao {
        return appDataBase.photoDao()
    }

    @Provides
    @Singleton
    internal fun provideMotivoDao(appDataBase: AppDataBase): MotivoDao {
        return appDataBase.motivoDao()
    }

    @Provides
    @Singleton
    internal fun provideDetalleGrupoDao(appDataBase: AppDataBase): DetalleGrupoDao {
        return appDataBase.detalleGrupoDao()
    }

    @Provides
    @Singleton
    internal fun provideGrandesClientesDao(appDataBase: AppDataBase): GrandesClientesDao {
        return appDataBase.grandesClientesDao()
    }

    @Provides
    @Singleton
    internal fun provideMarcaDao(appDataBase: AppDataBase): MarcaDao {
        return appDataBase.marcaDao()
    }

    @Provides
    @Singleton
    internal fun provideOperarioGpsDao(appDataBase: AppDataBase): OperarioGpsDao {
        return appDataBase.operarioGpsDao()
    }

    @Provides
    @Singleton
    internal fun provideOperarioBatteryGpsDao(appDataBase: AppDataBase): OperarioBatteryDao {
        return appDataBase.operarioBatteryDao()
    }
}
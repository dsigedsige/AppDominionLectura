package com.dsige.dominion.lectura.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dsige.dominion.lectura.data.local.dao.*
import com.dsige.dominion.lectura.data.local.entity.*

@Database(
    entities = [
        Usuario::class,
        OperarioGps::class,
        OperarioBattery::class,
        Servicio::class,
        SuministroLectura::class,
        SuministroCortes::class,
        SuministroReconexion::class,
        Registro::class,
        Photo::class,
        Motivo::class,
        DetalleGrupo::class,
        GrandesClientes::class,
        Marca::class
    ],
    version = 13,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDataBase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun servicioDao(): ServicioDao
    abstract fun lecturaDao(): LecturaDao
    abstract fun corteDao(): CorteDao
    abstract fun reconexionDao(): ReconexionDao


    abstract fun registroDao(): RegistroDao
    abstract fun photoDao(): PhotoDao
    abstract fun motivoDao(): MotivoDao
    abstract fun detalleGrupoDao(): DetalleGrupoDao
    abstract fun grandesClientesDao(): GrandesClientesDao
    abstract fun marcaDao(): MarcaDao

    abstract fun operarioGpsDao(): OperarioGpsDao
    abstract fun operarioBatteryDao(): OperarioBatteryDao

    companion object {
        @Volatile
        var INSTANCE: AppDataBase? = null
        const val DB_NAME = "reparto_db"
    }
}
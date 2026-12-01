package com.dsige.dominion.lectura.data.local

import androidx.room.TypeConverter
import com.dsige.dominion.lectura.data.local.entity.EstadoEnvioFoto

class Converters {

    @TypeConverter
    fun fromEstadoEnvioFoto(value: EstadoEnvioFoto): String = value.name

    @TypeConverter
    fun toEstadoEnvioFoto(value: String): EstadoEnvioFoto =
        EstadoEnvioFoto.valueOf(value)
}

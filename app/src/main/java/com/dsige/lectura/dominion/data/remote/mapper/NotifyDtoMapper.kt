package com.dsige.lectura.dominion.data.remote.mapper

import com.dsige.lectura.dominion.data.remote.dto.NotifyDto
import com.dsige.lectura.dominion.domain.model.NotifyModel

fun NotifyDto.toDomain() = NotifyModel(
    cliente = cliente,
    direccion = direccion,
    estadoBloqueo = estadoBloqueo,
    fecha = fecha,
    mensaje = mensaje,
    operario = operario,
    suministro = suministro,
    suministroNumero = suministroNumero,
    telefono = telefono,
    id = id
)

fun NotifyModel.toDto() = NotifyDto(
    cliente = cliente,
    direccion = direccion,
    estadoBloqueo = estadoBloqueo,
    fecha = fecha,
    mensaje = mensaje,
    operario = operario,
    suministro = suministro,
    suministroNumero = suministroNumero,
    telefono = telefono,
    id = id
)
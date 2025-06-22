package com.dsige.lectura.dominion.presentation.model

import com.dsige.lectura.dominion.domain.model.NotifyModel

// Mapper de UI a Domain
fun NotifyUiModel.toDomain() = NotifyModel(
    id = id,
    cliente = cliente,
    direccion = direccion,
    estadoBloqueo = estadoBloqueo,
    fecha = fecha,
    mensaje = mensaje,
    operario = operario,
    suministro = suministro,
    suministroNumero = suministroNumero,
    telefono = telefono
)

// Mapper de Domain a UI
fun NotifyModel.toUi() = NotifyUiModel(
    id = id,
    cliente = cliente,
    direccion = direccion,
    estadoBloqueo = estadoBloqueo,
    fecha = fecha,
    mensaje = mensaje,
    operario = operario,
    suministro = suministro,
    suministroNumero = suministroNumero,
    telefono = telefono
)
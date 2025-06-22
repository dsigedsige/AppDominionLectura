package com.dsige.lectura.dominion.data.remote.dto

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

data class NotifyDto(
    @get:PropertyName("Cliente") @set:PropertyName("Cliente")
    var cliente: String = "",
    @get:PropertyName("Direccion") @set:PropertyName("Direccion")
    var direccion: String = "",
    @get:PropertyName("EstadoBloqueo") @set:PropertyName("EstadoBloqueo")
    var estadoBloqueo: Int = 0,
    @get:PropertyName("Fecha") @set:PropertyName("Fecha")
    var fecha:  Timestamp? = null,
    @get:PropertyName("Mensaje") @set:PropertyName("Mensaje")
    var mensaje: String = "",
    @get:PropertyName("Operario") @set:PropertyName("Operario")
    var operario: String = "",
    @get:PropertyName("Suministro") @set:PropertyName("Suministro")
    var suministro: String = "",
    @get:PropertyName("SuministroNumero") @set:PropertyName("SuministroNumero")
    var suministroNumero: String = "",
    @get:PropertyName("Telefono") @set:PropertyName("Telefono")
    var telefono: String = "",
    @get:PropertyName("Id") @set:PropertyName("Id")
    var id: String = ""
)
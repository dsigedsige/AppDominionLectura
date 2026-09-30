package com.dsige.dominion.lectura.presentation.model

import com.google.firebase.Timestamp

data class NotifyUiModel(
    val id: String = "",
    val cliente: String = "",
    val direccion: String = "",
    val estadoBloqueo: Int = 0,
    val fecha: Timestamp? = null,
    val mensaje: String = "",
    val operario: String = "",
    val suministro: String = "",
    val suministroNumero: String = "",
    val telefono: String = ""
)
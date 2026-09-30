package com.dsige.dominion.lectura.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
open class Marca {
    @PrimaryKey
    var marcaMedidorId: Int = 0
    var nombre: String = ""
}
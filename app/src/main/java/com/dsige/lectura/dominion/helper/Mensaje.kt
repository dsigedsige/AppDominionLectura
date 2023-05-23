package com.dsige.lectura.dominion.helper

open class Mensaje {
    var codigoBase: Int = 0
    var codigoRetorno: Int = 0
    var codigoAlterno  : Int = 0
    var codigo: Int = 0
    var mensaje: String = ""
    var detalle: List<MensajeDetalle> = ArrayList()
}

fun Mensaje.noInternet() = this.apply {
    codigoBase = -1
    codigoRetorno = -1
    codigoAlterno = -1
    codigo = -1
    mensaje = "No hay conexión a internet"
    detalle = listOf(MensajeDetalle().apply {
        mensaje = "Error, no hay conexión a internet"
    })
}

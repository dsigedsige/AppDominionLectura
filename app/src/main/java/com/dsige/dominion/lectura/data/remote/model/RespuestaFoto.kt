package com.dsige.dominion.lectura.data.remote.model

data class RespuestaFoto(
    val ok: Boolean,
    val nombre: String,
    val hash: String,
    val codigo: String?,
    val mensaje: String?
)

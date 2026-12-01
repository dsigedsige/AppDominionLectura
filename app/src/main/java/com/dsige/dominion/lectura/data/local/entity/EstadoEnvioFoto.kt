package com.dsige.dominion.lectura.data.local.entity

enum class EstadoEnvioFoto {
    PENDIENTE,
    ENVIANDO,
    CONFIRMADA,
    ERROR,
    BLOQUEADA  // 409 NOMBRE_DUPLICADO — excluida de reintentos automáticos
}

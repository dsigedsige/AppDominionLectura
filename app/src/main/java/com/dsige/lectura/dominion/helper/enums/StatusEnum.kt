package com.dsige.lectura.dominion.helper.enums

import com.dsige.lectura.dominion.helper.annotation.Status

enum class StatusEnum(
    @Status var mKey: String, private var description: String
) {
    LECTURA("${Status.LECTURA}", "LECTURA"),
    RELECTURA("${Status.RELECTURA}", "RELECTURA"),
    CORTE("${Status.CORTE}", "CORTE"),
    RECONEXION("${Status.RECONEXION}", "RECONEXION");


    @Status
    fun getKey(): String = mKey

    fun setKey(@Status key: String) {
        mKey = key
    }

    fun getDescription(): String = description

    fun setDescription(value: String) {
        description = value
    }

    companion object {
        fun byKey(@Status mKey: String): StatusEnum? {
            return when (mKey) {
                "${Status.LECTURA}" -> LECTURA
                "${Status.RELECTURA}" -> RELECTURA
                "${Status.CORTE}" -> CORTE
                "${Status.RECONEXION}" -> RECONEXION
                else -> null
            }
        }
    }
}
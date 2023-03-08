package com.dsige.lectura.dominion.helper.annotation

@Target(AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.PROPERTY, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.SOURCE)
@MustBeDocumented
annotation class Status {
    companion object {
        const val LECTURA = 1
        const val RELECTURA = 2
        const val CORTE = 3
        const val RECONEXION = 4
    }
}

package com.dsige.lectura.dominion.helper

object Constants {
    const val LECTURA = 1
    const val RELECTURA = 2
    const val CORTE = 3
    const val RECONEXION = 4
    const val LECTURA_OBSERVADAS = 6
    const val TAPAS = 9
    const val RECUPEROS = 10
    const val AVISOS = 11

    object Services {
        const val SERVICES_LECTURA = "Lectura"
        const val SERVICES_LECTURA_OBSERVADAS = "Lectura Observadas"
        const val SERVICES_TAPAS = "Tapas"
        const val SERVICES_RECUPEROS = "Recuperos"
        const val SERVICES_AVISOS = "Avisos"
        const val SERVICES_RELECTURA= "Relectura"
        const val TOKEN_PREFS = "fcm_token"
        const val TOKEN = "TOKEN"
    }

    object Observations{
        const val LECTURA_OK= "LECTURA OK"
    }

    object NotificationServices{
        const val NOTIFICATION_DB = "NotificacionesXoperarios"
        const val SUMINISTRO = "Suministro"
    }

    const val PHOTO = 1
    const val GALLERY = 2

    object RelecturaValues {
        const val OBSERVATION = 1
        const val MOTIVO = 2
        const val GROUP_NINE = "9"
    }
}

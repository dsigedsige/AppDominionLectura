package com.dsige.dominion.lectura.helper

object Constants {
    const val LECTURA = 1
    const val RELECTURA = 2
    const val CORTE = 3
    const val RECONEXION = 4
    const val LECTURA_OBSERVADAS = 6
    const val LECTURA_MANUAL = 7
    const val TAPAS = 9
    const val RECUPEROS = 10
    const val AVISOS = 11

    object PhotoLimits {
        const val SINGLE = 1
        const val TAPAS = 2
        const val RELECTURA = 2
        const val CORTE = 2
        const val RECONEXION = 3
        const val LECTURA_FACHADA = 2
    }

    object PhotoFlags {
        const val FACHADA_ENABLED = 1
        const val TIPO_ENTRADA_FACHADA = 1
        const val PARENT_RECONEXION_FIRMA = 92
    }

    object GroupDetails {
        const val CAMBIO_MEDIDOR = 5
    }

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

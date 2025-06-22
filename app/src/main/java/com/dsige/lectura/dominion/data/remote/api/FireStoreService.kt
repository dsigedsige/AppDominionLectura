package com.dsige.lectura.dominion.data.remote.api

import com.dsige.lectura.dominion.data.remote.dto.NotifyDto
import com.dsige.lectura.dominion.helper.Constants.NotificationServices.NOTIFICATION_DB
import com.dsige.lectura.dominion.helper.Constants.NotificationServices.SUMINISTRO
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import javax.inject.Inject

class FireStoreService @Inject constructor(private val db: FirebaseFirestore) {

    private val collection = db.collection(NOTIFICATION_DB)

    fun insertNotificacion(notificacion: NotifyDto, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        collection.add(notificacion)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun listenNotificaciones(onDataChanged: (List<NotifyDto>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration {
        return collection.addSnapshotListener { snapshots, error ->
            if (error != null) {
                onError(error)
                return@addSnapshotListener
            }
            val notificaciones = snapshots?.documents?.map { doc ->
                val notificacion = doc.toObject(NotifyDto::class.java)!!
                notificacion.copy(id = doc.id)
            } ?: emptyList()
            onDataChanged(notificaciones)
        }
    }

    fun updateNotificacion(notificacion: NotifyDto, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        if (notificacion.id.isEmpty()) return onFailure(Exception("ID no encontrado"))
        collection.document(notificacion.id).set(notificacion)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun deleteNotificacion(notificacionId: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        collection.document(notificacionId).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun getNotificacionById(
        id: String,
        onSuccess: (NotifyDto) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        collection.document(id)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val notificacion = document.toObject(NotifyDto::class.java)!!.copy(id = document.id)
                    onSuccess(notificacion)
                } else {
                    onFailure(Exception("No se encontró la notificación"))
                }
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun checkIfNotifyExists(
        suministro: String,
        onResult: (NotifyDto?) -> Unit,
        onError: (Exception) -> Unit
    ) {
        collection
            .whereEqualTo(SUMINISTRO, suministro)
            .limit(1)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (!querySnapshot.isEmpty) {
                    val document = querySnapshot.documents[0]
                    val notificacion = document.toObject(NotifyDto::class.java)?.copy(id = document.id)
                    onResult(notificacion) // Si existe, devolvemos la notificación
                } else {
                    onResult(null) // No existe
                }
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }

    fun getListenNotifyBySuministro(
        suministro: String,
        onDataChanged: (NotifyDto?) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return collection
            .whereEqualTo(SUMINISTRO, suministro)
            .limit(1)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                val documento = snapshots?.documents?.firstOrNull()
                val notificacion = documento?.toObject(NotifyDto::class.java)?.copy(id = documento.id)

                onDataChanged(notificacion)
            }
    }

    fun getListenNotifyByState(estado: String, onDataChanged: (List<NotifyDto>) -> Unit, onError: (Exception) -> Unit): ListenerRegistration {
        return collection
            .whereEqualTo("EstadoBloqueo", estado)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                val notificaciones = snapshots?.documents?.map { doc ->
                    val notificacion = doc.toObject(NotifyDto::class.java)!!
                    notificacion.copy(id = doc.id)
                } ?: emptyList()

                onDataChanged(notificaciones)
            }
    }
}
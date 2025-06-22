package com.dsige.lectura.dominion.data.repository

import com.dsige.lectura.dominion.data.remote.api.FireStoreService
import com.dsige.lectura.dominion.data.remote.mapper.toDomain
import com.dsige.lectura.dominion.data.remote.mapper.toDto
import com.dsige.lectura.dominion.domain.model.NotifyModel
import com.dsige.lectura.dominion.domain.repository.NotifyRepository
import com.google.firebase.firestore.ListenerRegistration
import javax.inject.Inject

class NotifyRepositoryImpl @Inject constructor(
    private val firestoreService: FireStoreService
) : NotifyRepository {

    override fun insertNotify(notify: NotifyModel, onResult: (Result<Unit>) -> Unit) {
        firestoreService.insertNotificacion(notify.toDto(), {
            onResult(Result.success(Unit))
        }, { exception ->
            onResult(Result.failure(exception))
        })
    }

    override fun listenNotify(
        onDataChanged: (List<NotifyModel>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return firestoreService.listenNotificaciones({ dtoList ->
            onDataChanged(dtoList.map { it.toDomain() })
        }, onError)
    }

    override fun listenNotifyBySuministro(
        suministro: String,
        onDataChanged: (NotifyModel?) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return firestoreService.getListenNotifyBySuministro(suministro, { dtoList ->
            onDataChanged(dtoList?.toDomain())
        }, onError)
    }

    override fun listenNotifyByState(
        state: String,
        onDataChanged: (List<NotifyModel>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return firestoreService.getListenNotifyByState(state, { dtoList ->
            onDataChanged(dtoList.map { it.toDomain() })
        }, onError)
    }

    override fun updateNotify(notify: NotifyModel, onResult: (Result<Unit>) -> Unit) {
        firestoreService.checkIfNotifyExists(
            notify.suministro,
            onResult = { existingNotify ->
                if (existingNotify != null) {
                    firestoreService.updateNotificacion(
                        notify.copy(id = existingNotify.id).toDto(),
                        { onResult(Result.success(Unit)) },
                        { exception -> onResult(Result.failure(exception)) }
                    )
                } else {
                    // Insertar
                    firestoreService.insertNotificacion(
                        notify.toDto(),
                        { onResult(Result.success(Unit)) },
                        { exception -> onResult(Result.failure(exception)) }
                    )
                }
            },
            onError = { exception -> onResult(Result.failure(exception)) }
        )
    }

    override fun deleteNotify(notifyId: String, onResult: (Result<Unit>) -> Unit) {
        firestoreService.deleteNotificacion(notifyId, {
            onResult(Result.success(Unit))
        }, { exception ->
            onResult(Result.failure(exception))
        })
    }

    override fun getNotifyById(
        notifyId: String,
        onSuccess: (NotifyModel) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firestoreService.getNotificacionById(notifyId, { dto ->
            onSuccess(dto.toDomain())
        }, onFailure)
    }
}
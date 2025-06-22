package com.dsige.lectura.dominion.domain.repository

import com.dsige.lectura.dominion.domain.model.NotifyModel
import com.google.firebase.firestore.ListenerRegistration

interface NotifyRepository {

    fun insertNotify(notify: NotifyModel, onResult: (Result<Unit>) -> Unit)

    fun listenNotify(
        onDataChanged: (List<NotifyModel>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration

    fun listenNotifyBySuministro(
        suministro: String,
        onDataChanged: (NotifyModel?) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration

    fun listenNotifyByState(
        state: String,
        onDataChanged: (List<NotifyModel>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration

    fun updateNotify(notify: NotifyModel, onResult: (Result<Unit>) -> Unit)

    fun deleteNotify(notifyId: String, onResult: (Result<Unit>) -> Unit)

    fun getNotifyById(
        notifyId: String,
        onSuccess: (NotifyModel) -> Unit,
        onFailure: (Exception) -> Unit
    )
}
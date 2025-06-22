package com.dsige.lectura.dominion.domain.usecase

import com.dsige.lectura.dominion.domain.model.NotifyModel
import com.dsige.lectura.dominion.domain.repository.AppRepository
import com.dsige.lectura.dominion.domain.repository.NotifyRepository
import com.google.firebase.firestore.ListenerRegistration
import javax.inject.Inject

data class NotifyUseCases(
    val getUserNameUseCase: GetUserNameUseCase,
    val insertNotifyUseCase: InsertNotifyUseCase,
    val listenNotifyUseCase: ListenNotifyUseCase,
    val listenNotifyBySuministroUseCase: ListenNotifyBySuministroUseCase,
    val listenNotifyByStateUseCase: ListenNotifyByStateUseCase,
    val updateNotifyUseCase: UpdateNotifyUseCase,
    val deleteNotifyUseCase: DeleteNotifyUseCase,
    val getNotifyByIdUseCase: GetNotifyByIdUseCase
)

class GetUserNameUseCase @Inject constructor(private val repository: AppRepository) {
    suspend operator fun invoke(): String = repository.getUserName()

}

class InsertNotifyUseCase @Inject constructor(private val repository: NotifyRepository) {
    operator fun invoke(notify: NotifyModel, onResult: (Result<Unit>) -> Unit) {
        repository.insertNotify(notify, onResult)
    }
}

class ListenNotifyUseCase @Inject constructor(private val repository: NotifyRepository) {
    operator fun invoke(
        onDataChanged: (List<NotifyModel>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return repository.listenNotify(onDataChanged, onError)
    }
}

class UpdateNotifyUseCase @Inject constructor(private val repository: NotifyRepository) {
    operator fun invoke(notify: NotifyModel, onResult: (Result<Unit>) -> Unit) {
        repository.updateNotify(notify, onResult)
    }
}

class DeleteNotifyUseCase @Inject constructor(private val repository: NotifyRepository) {
    operator fun invoke(notifyId: String, onResult: (Result<Unit>) -> Unit) {
        repository.deleteNotify(notifyId, onResult)
    }
}


class ListenNotifyBySuministroUseCase @Inject constructor(private val repository: NotifyRepository) {
    operator fun invoke(
        suministro: String,
        onDataChanged: (NotifyModel?) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return repository.listenNotifyBySuministro(suministro, onDataChanged, onError)
    }
}

class ListenNotifyByStateUseCase @Inject constructor(private val repository: NotifyRepository) {
    operator fun invoke(
        state: String,
        onDataChanged: (List<NotifyModel>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return repository.listenNotifyByState(state, onDataChanged, onError)
    }
}

class GetNotifyByIdUseCase @Inject constructor(private val repository: NotifyRepository) {
    operator fun invoke(
        notifyId: String,
        onSuccess: (NotifyModel) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        return repository.getNotifyById(notifyId, onSuccess, onFailure)
    }
}



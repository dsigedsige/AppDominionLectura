package com.dsige.dominion.lectura.presentation.viewModel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NotifyViewModel @Inject constructor(
//    private val notifyUseCases: NotifyUseCases
) : ViewModel() {

//    private val _state = MutableStateFlow<NotifyState>(NotifyState.Loading)
//    val state: StateFlow<NotifyState> = _state
//
//    private var listener: ListenerRegistration? = null
//
//    fun startListeningBySuministro(suministro: String) {
//        listener?.remove()
//        listener = notifyUseCases.listenNotifyBySuministroUseCase(
//            suministro,
//            onDataChanged = { notifies ->
//                _state.value = NotifyState.Success(notifies?.toUi())
//            },
//            onError = { exception ->
//                _state.value = NotifyState.Error(exception.message ?: "Error desconocido")
//            }
//        )
//    }
//
//    fun updateNotify(notify: NotifyModel) {
//        viewModelScope.launch {
//            val userName = notifyUseCases.getUserNameUseCase()
//
//            val model = notify.copy(operario = userName)
//
//            notifyUseCases.updateNotifyUseCase(model) { result ->
//                result.onFailure {
//                    _state.value = NotifyState.Error(it.message ?: "Error al insertar")
//                }
//            }
//        }
//    }
//
//    fun deleteNotify(notifyId: String) {
//        viewModelScope.launch {
//            notifyUseCases.deleteNotifyUseCase(notifyId) { result ->
//                result.onFailure {
//                    _state.value = NotifyState.Error(it.message ?: "Error al eliminar")
//                }
//            }
//        }
//    }
//
//    fun getNotifyById(notifyId: String, onSuccess: (NotifyModel) -> Unit) {
//        notifyUseCases.getNotifyByIdUseCase(
//            notifyId,
//            onSuccess = onSuccess,
//            onFailure = {
//                _state.value = NotifyState.Error(it.message ?: "Error al obtener notificación")
//            }
//        )
//    }
//
//    override fun onCleared() {
//        super.onCleared()
//        listener?.remove()
//    }
}
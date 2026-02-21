package com.dsige.lectura.dominion.presentation.state

import com.dsige.lectura.dominion.presentation.model.NotifyUiModel

sealed class NotifyState {
    data object Loading : NotifyState()
    data class Success(val notifies: NotifyUiModel?) : NotifyState()
    data class Error(val message: String) : NotifyState()
}
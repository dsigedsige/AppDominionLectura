package com.dsige.dominion.lectura.presentation.state

import com.dsige.dominion.lectura.presentation.model.NotifyUiModel

sealed class NotifyState {
    data object Loading : NotifyState()
    data class Success(val notifies: NotifyUiModel?) : NotifyState()
    data class Error(val message: String) : NotifyState()
}
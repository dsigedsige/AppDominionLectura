package com.dsige.lectura.dominion.data.local.model

data class AppResult<T>(val data: T?,
                       val error: Exception?)
fun <T> resultError(error: Exception) = AppResult<T>(null, error)
fun <T> resultData(data: T) = AppResult<T>(data, null)
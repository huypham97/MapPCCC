package com.example.mappccc.data.network.common

import java.io.IOException

sealed class NetworkResponseError(message: String, cause: Throwable? = null) : RuntimeException(message, cause) {
    data class HttpError(val code: Int, override val message: String, val errorBody: String?) : NetworkResponseError(message)
    data class NetworkError(override val cause: IOException) : NetworkResponseError(cause.message ?: "Network error", cause)
    data class UnknownError(override val cause: Throwable) : NetworkResponseError(cause.message ?: "Unknown error", cause)
}

class NoConnectivityException(message: String = "No network available") : IOException(message)
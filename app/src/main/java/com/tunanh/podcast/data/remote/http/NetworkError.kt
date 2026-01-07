package com.tunanh.podcast.data.remote.http

sealed class NetworkError {
    object Timeout : NetworkError()
    object NoNetwork : NetworkError()
    data class Http(val statusCode: Int, val body: String?) : NetworkError()
    object CacheMiss : NetworkError()
    data class Parsing(val reason: String?) : NetworkError()
    data class Unknown(val cause: Throwable?) : NetworkError()
}

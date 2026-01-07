package com.tunanh.podcast.data.remote.podcast

import com.tunanh.podcast.data.remote.http.NetworkError

sealed class RemoteResult<out T> {
    data class Success<T>(val data: T) : RemoteResult<T>()
    data class Failure(val error: NetworkError) : RemoteResult<Nothing>()
}

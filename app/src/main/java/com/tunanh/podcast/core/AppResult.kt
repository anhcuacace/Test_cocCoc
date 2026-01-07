package com.tunanh.podcast.core

import com.tunanh.podcast.domain.model.AppError

sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Failure(val error: AppError, val throwable: Throwable? = null) : AppResult<Nothing>()
}

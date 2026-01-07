package com.tunanh.podcast.domain.model

sealed class AppError {
    object NoNetwork : AppError()
    object Timeout : AppError()
    object Server : AppError()
    object NotFound : AppError()
    object CacheMiss : AppError()
    object Parsing : AppError()
    object Unknown : AppError()
}

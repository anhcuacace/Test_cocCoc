package com.tunanh.podcast.presentation.common

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tunanh.podcast.R
import com.tunanh.podcast.domain.model.AppError

@StringRes
fun AppError.toMessageRes(): Int {
    return when (this) {
        AppError.NoNetwork -> R.string.error_no_network
        AppError.Timeout -> R.string.error_timeout
        AppError.Server -> R.string.error_server
        AppError.NotFound -> R.string.error_not_found
        AppError.CacheMiss -> R.string.error_cache_miss
        AppError.Parsing -> R.string.error_parsing
        AppError.Unknown -> R.string.error_generic
    }
}

@Composable
fun AppError.toMessage(): String {
    return stringResource(id = toMessageRes())
}

suspend fun SnackbarHostState.showError(context: Context, error: AppError) {
    showSnackbar(context.getString(error.toMessageRes()))
}

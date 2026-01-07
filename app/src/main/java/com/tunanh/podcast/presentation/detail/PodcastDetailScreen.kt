package com.tunanh.podcast.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.tunanh.podcast.R
import com.tunanh.podcast.presentation.common.showError
import com.tunanh.podcast.presentation.design.NowPlayingBackground

@Composable
fun PodcastDetailScreen(
    viewModel: PodcastDetailViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is PodcastDetailEffect.ShowError -> {
                    snackbarHostState.showError(context, effect.error)
                }
                PodcastDetailEffect.NavigateBack -> onBack()
                is PodcastDetailEffect.StartDownload -> handleDownload(context, effect.track, snackbarHostState)
            }
        }
    }

    Scaffold(
        containerColor = NowPlayingBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets.systemBars
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NowPlayingBackground)
                .padding(paddingValues)
        ) {
            when (val uiState = state) {
                PodcastDetailState.Loading -> LoadingState(
                    message = stringResource(id = R.string.state_loading_detail)
                )

                is PodcastDetailState.Error -> ErrorStateDetail(
                    error = uiState.error,
                    onRetry = { viewModel.onIntent(PodcastDetailIntent.Retry) }
                )

                is PodcastDetailState.Content -> DetailContent(
                    state = uiState,
                    playbackState = playbackState,
                    onBack = { viewModel.onIntent(PodcastDetailIntent.Back) },
                    onSelectTab = { viewModel.onIntent(PodcastDetailIntent.SelectTab(it)) },
                    onRetryContent = { viewModel.onIntent(PodcastDetailIntent.RetryContent) },
                    onTogglePlayback = { viewModel.onIntent(PodcastDetailIntent.ToggleAudio(it)) },
                    onSeek = { viewModel.onIntent(PodcastDetailIntent.SeekTo(it)) },
                    onDownload = { viewModel.onIntent(PodcastDetailIntent.DownloadAudio(it)) }
                )
            }
        }
    }
}

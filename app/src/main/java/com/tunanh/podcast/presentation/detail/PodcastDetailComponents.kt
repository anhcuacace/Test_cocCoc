package com.tunanh.podcast.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tunanh.podcast.R
import com.tunanh.podcast.core.audio.PlaybackState
import com.tunanh.podcast.domain.model.AppError
import com.tunanh.podcast.domain.model.AudioTrack
import com.tunanh.podcast.presentation.common.toMessage
import com.tunanh.podcast.presentation.design.LocalPodcastTypography
import com.tunanh.podcast.presentation.design.NowPlayingBody
import com.tunanh.podcast.presentation.design.NowPlayingMuted
import com.tunanh.podcast.presentation.design.NowPlayingSurface
import com.tunanh.podcast.presentation.design.NowPlayingTabBackground
import com.tunanh.podcast.presentation.design.NowPlayingTitle

@Composable
internal fun DetailContent(
    state: PodcastDetailState.Content,
    playbackState: PlaybackState,
    onBack: () -> Unit,
    onSelectTab: (PodcastDetailTab) -> Unit,
    onRetryContent: () -> Unit,
    onTogglePlayback: (AudioTrack) -> Unit,
    onSeek: (Float) -> Unit,
    onDownload: (AudioTrack) -> Unit
) {
    val currentTrack = remember(state.audioTracks, state.podcast.primaryAudio) {
        state.audioTracks.firstOrNull() ?: state.podcast.primaryAudio
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DetailTopBar(
            onBack = onBack,
            onDownload = { currentTrack?.let(onDownload) },
            downloadEnabled = currentTrack != null
        )
        DetailTabs(selectedTab = state.selectedTab, onSelectTab = onSelectTab)
        when (state.selectedTab) {
            PodcastDetailTab.NowPlaying -> NowPlayingPanel(
                podcast = state.podcast,
                audioTracks = state.audioTracks,
                playbackState = playbackState,
                onTogglePlayback = onTogglePlayback,
                onSeek = onSeek,
                modifier = Modifier.weight(1f)
            )

            PodcastDetailTab.Content -> ContentPanel(
                contentState = state.contentState,
                onRetry = onRetryContent,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DetailTopBar(
    onBack: () -> Unit,
    onDownload: () -> Unit,
    downloadEnabled: Boolean
) {
    val typography = LocalPodcastTypography.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = stringResource(id = R.string.action_back),
                tint = NowPlayingTitle
            )
        }
        Text(
            text = stringResource(id = R.string.title_now_playing),
            style = typography.headline.semiBold,
            color = NowPlayingTitle,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
        IconButton(onClick = onDownload, enabled = downloadEnabled) {
            Icon(
                imageVector = Icons.Default.FileDownload,
                contentDescription = stringResource(id = R.string.action_download),
                tint = if (downloadEnabled) NowPlayingTitle else NowPlayingMuted
            )
        }
        Spacer(modifier = Modifier.size(4.dp))
    }
}

@Composable
private fun DetailTabs(
    selectedTab: PodcastDetailTab,
    onSelectTab: (PodcastDetailTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NowPlayingTabBackground)
            .padding(4.dp)
    ) {
        TabChip(
            label = stringResource(id = R.string.tab_now_playing),
            selected = selectedTab == PodcastDetailTab.NowPlaying,
            onClick = { onSelectTab(PodcastDetailTab.NowPlaying) },
            modifier = Modifier.weight(1f)
        )
        TabChip(
            label = stringResource(id = R.string.tab_content),
            selected = selectedTab == PodcastDetailTab.Content,
            onClick = { onSelectTab(PodcastDetailTab.Content) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalPodcastTypography.current
    val background = if (selected) NowPlayingSurface else androidx.compose.ui.graphics.Color.Transparent
    val textColor = if (selected) NowPlayingTitle else NowPlayingMuted
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = background,
        modifier = modifier.height(36.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = textColor,
                style = typography.caption1.semiBold
            )
        }
    }
}

@Composable
private fun ContentPanel(
    contentState: PodcastDetailContentState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (contentState) {
        PodcastDetailContentState.Idle,
        PodcastDetailContentState.Loading -> LoadingState(
            message = stringResource(id = R.string.state_loading_content),
            modifier = modifier
        )

        is PodcastDetailContentState.Error -> ErrorStateDetail(
            error = contentState.error,
            onRetry = onRetry,
            modifier = modifier
        )

        is PodcastDetailContentState.Loaded -> {
            val paragraphs = remember(contentState.content) {
                splitContent(contentState.content)
            }
            if (paragraphs.isEmpty()) {
                EmptyContent(modifier = modifier)
            } else {
                val typography = LocalPodcastTypography.current
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(paragraphs) { _, paragraph ->
                        Text(
                            text = paragraph,
                            style = typography.body.regular,
                            color = NowPlayingBody
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun LoadingState(
    message: String,
    modifier: Modifier = Modifier
) {
    val typography = LocalPodcastTypography.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = NowPlayingTitle)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = typography.body.regular,
            color = NowPlayingBody,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun EmptyContent(modifier: Modifier = Modifier) {
    val typography = LocalPodcastTypography.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = R.string.state_content_empty),
            style = typography.body.regular,
            color = NowPlayingBody,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun ErrorStateDetail(
    error: AppError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalPodcastTypography.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = error.toMessage(),
            style = typography.body.regular,
            color = NowPlayingBody,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = NowPlayingSurface,
                contentColor = NowPlayingTitle
            )
        ) {
            Text(stringResource(id = R.string.action_retry))
        }
    }
}

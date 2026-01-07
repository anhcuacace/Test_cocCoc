package com.tunanh.podcast.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tunanh.podcast.R
import com.tunanh.podcast.core.audio.PlaybackState
import com.tunanh.podcast.core.audio.PlaybackStatus
import com.tunanh.podcast.domain.model.AudioTrack
import com.tunanh.podcast.domain.model.Podcast
import com.tunanh.podcast.presentation.common.RemoteImage
import com.tunanh.podcast.presentation.design.LocalPodcastTypography
import com.tunanh.podcast.presentation.design.NowPlayingBody
import com.tunanh.podcast.presentation.design.NowPlayingMuted
import com.tunanh.podcast.presentation.design.NowPlayingSurface
import com.tunanh.podcast.presentation.design.NowPlayingTitle
import com.tunanh.podcast.presentation.design.NowPlayingWaveInactive
import com.tunanh.podcast.presentation.design.NowPlayingWaveformBarCorner
import com.tunanh.podcast.presentation.design.NowPlayingWaveformBarHeights
import com.tunanh.podcast.presentation.design.NowPlayingWaveformBarSpacing
import com.tunanh.podcast.presentation.design.NowPlayingWaveformBarWidth
import com.tunanh.podcast.presentation.design.NowPlayingWaveformHeight
import com.tunanh.podcast.presentation.design.NowPlayingWaveformMaxBarHeightDp
import com.tunanh.podcast.presentation.design.pxToDp
import kotlin.math.roundToInt

@Composable
internal fun NowPlayingPanel(
    podcast: Podcast,
    audioTracks: List<AudioTrack>,
    playbackState: PlaybackState,
    onTogglePlayback: (AudioTrack) -> Unit,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalPodcastTypography.current
    val track = remember(playbackState.track, audioTracks, podcast.primaryAudio) {
        playbackState.track
            ?: audioTracks.firstOrNull()
            ?: podcast.primaryAudio
    }
    val isCurrent = remember(track, playbackState.track) {
        track != null && playbackState.track?.url == track.url
    }
    val isPlaying = remember(playbackState.status, isCurrent) {
        playbackState.status == PlaybackStatus.Playing && isCurrent
    }
    val isBuffering = remember(playbackState.status, isCurrent) {
        playbackState.status == PlaybackStatus.Buffering && isCurrent
    }
    val hasError = remember(playbackState.status, isCurrent) {
        playbackState.status == PlaybackStatus.Error && isCurrent
    }
    val positionMs = if (isCurrent) playbackState.positionMs else 0L
    val durationMs = if (isCurrent) playbackState.durationMs else 0L
    val progress = if (isCurrent) playbackState.progress else 0f
    val startTimeText = remember(positionMs) { formatMillis(positionMs) }
    val endTimeText = if (durationMs > 0) {
        remember(durationMs) { formatMillis(durationMs) }
    } else {
        stringResource(id = R.string.label_time_end_placeholder)
    }
    val summaryScroll = rememberScrollState()

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RemoteImage(
            imageUrl = podcast.imageUrl,
            contentDescription = podcast.title,
            modifier = Modifier
                .size(280.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentScale = ContentScale.Crop,
            showLoadingIndicator = true,
            placeholderColor = Color.Transparent
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = podcast.title,
                style = typography.title2.semiBold,
                color = NowPlayingTitle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = podcast.category.displayLabel,
                style = typography.caption1.medium,
                color = NowPlayingMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (podcast.summary.isNotBlank()) {
                Text(
                    text = podcast.summary,
                    style = typography.body.regular,
                    color = NowPlayingBody,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .verticalScroll(summaryScroll)
                )
            }
        }
        AudioWaveform(
            progress = progress,
            onSeek = onSeek,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = startTimeText,
                style = typography.caption1.medium,
                color = NowPlayingMuted
            )
            Text(
                text = endTimeText,
                style = typography.caption1.medium,
                color = NowPlayingMuted
            )
        }
        if (track == null) {
            Text(
                text = stringResource(id = R.string.state_audio_unavailable),
                style = typography.caption1.medium,
                color = NowPlayingMuted
            )
        }
        if (hasError) {
            Text(
                text = stringResource(id = R.string.audio_playback_failed),
                style = typography.caption1.medium,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        PlaybackControls(
            isPlaying = isPlaying,
            isBuffering = isBuffering,
            enabled = track != null,
            onPlayPause = { track?.let(onTogglePlayback) }
        )
        Spacer(
            modifier = Modifier.height(32.pxToDp())
        )
    }
}

@Composable
private fun AudioWaveform(
    progress: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var waveformWidth by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val bars = remember(waveformWidth) {
        if (waveformWidth == 0) {
            NowPlayingWaveformBarHeights
        } else {
            val barWidthPx = with(density) { (NowPlayingWaveformBarWidth + NowPlayingWaveformBarSpacing).toPx() }
            val barCount = (waveformWidth / barWidthPx).roundToInt().coerceAtLeast(8)
            List(barCount) { index -> NowPlayingWaveformBarHeights[index % NowPlayingWaveformBarHeights.size] }
        }
    }
    val activeBars = (progress * bars.size)
        .roundToInt()
        .coerceIn(0, bars.size)
    Row(
        modifier = modifier
            .height(NowPlayingWaveformHeight)
            .onSizeChanged { waveformWidth = it.width }
            .pointerInput(waveformWidth) {
                detectTapGestures { offset ->
                    if (waveformWidth > 0) {
                        val fraction = (offset.x / waveformWidth).coerceIn(0f, 1f)
                        onSeek(fraction)
                    }
                }
            },
        horizontalArrangement = Arrangement.spacedBy(NowPlayingWaveformBarSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        bars.forEachIndexed { index, heightFactor ->
            val color = if (index < activeBars) NowPlayingTitle else NowPlayingWaveInactive
            Box(
                modifier = Modifier
                    .width(NowPlayingWaveformBarWidth)
                    .height((heightFactor * NowPlayingWaveformMaxBarHeightDp).dp)
                    .clip(RoundedCornerShape(NowPlayingWaveformBarCorner))
                    .background(color)
            )
        }
    }
}

@Composable
private fun PlaybackControls(
    isPlaying: Boolean,
    isBuffering: Boolean,
    enabled: Boolean,
    onPlayPause: () -> Unit
) {
    val playIcon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow
    val playLabel = if (isPlaying) {
        stringResource(id = R.string.action_pause)
    } else {
        stringResource(id = R.string.action_play)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onPlayPause,
            enabled = enabled && !isBuffering,
            shape = CircleShape,
            color = if (enabled) NowPlayingSurface else NowPlayingSurface.copy(alpha = 0.45f)
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isBuffering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = NowPlayingTitle
                    )
                } else {
                    Icon(
                        imageVector = playIcon,
                        contentDescription = playLabel,
                        tint = NowPlayingTitle
                    )
                }
            }
        }
    }
}

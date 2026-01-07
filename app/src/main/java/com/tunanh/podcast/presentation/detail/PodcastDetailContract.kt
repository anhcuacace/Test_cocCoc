package com.tunanh.podcast.presentation.detail

import com.tunanh.podcast.core.audio.PlaybackState
import com.tunanh.podcast.domain.model.AppError
import com.tunanh.podcast.domain.model.AudioTrack
import com.tunanh.podcast.domain.model.Podcast

enum class PodcastDetailTab {
    NowPlaying,
    Content
}

sealed interface PodcastDetailContentState {
    data object Idle : PodcastDetailContentState
    data object Loading : PodcastDetailContentState
    data class Loaded(val content: String) : PodcastDetailContentState
    data class Error(val error: AppError) : PodcastDetailContentState
}

sealed interface PodcastDetailState {
    data object Loading : PodcastDetailState
    data class Content(
        val podcast: Podcast,
        val playback: PlaybackState,
        val selectedTab: PodcastDetailTab,
        val contentState: PodcastDetailContentState,
        val audioTracks: List<AudioTrack>
    ) : PodcastDetailState

    data class Error(val error: AppError) : PodcastDetailState
}

sealed interface PodcastDetailIntent {
    data class SelectTab(val tab: PodcastDetailTab) : PodcastDetailIntent
    data object Retry : PodcastDetailIntent
    data object RetryContent : PodcastDetailIntent
    data class DownloadAudio(val track: AudioTrack) : PodcastDetailIntent
    data class SeekTo(val progress: Float) : PodcastDetailIntent
    data class ToggleAudio(val track: AudioTrack) : PodcastDetailIntent
    data object Back : PodcastDetailIntent
}

sealed interface PodcastDetailEffect {
    data class ShowError(val error: AppError) : PodcastDetailEffect
    data class StartDownload(val track: AudioTrack) : PodcastDetailEffect
    data object NavigateBack : PodcastDetailEffect
}

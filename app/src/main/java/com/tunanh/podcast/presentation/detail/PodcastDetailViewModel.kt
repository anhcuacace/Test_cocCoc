package com.tunanh.podcast.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tunanh.podcast.core.AppResult
import com.tunanh.podcast.core.audio.AudioPlayer
import com.tunanh.podcast.core.audio.PlaybackState
import com.tunanh.podcast.core.audio.PlaybackStatus
import com.tunanh.podcast.domain.model.AudioTrack
import com.tunanh.podcast.domain.model.Podcast
import com.tunanh.podcast.domain.model.PodcastDetail
import com.tunanh.podcast.domain.repo.PodcastRepository
import com.tunanh.podcast.presentation.common.viewModelFactory
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PodcastDetailViewModel(
    private val repository: PodcastRepository,
    private val audioPlayer: AudioPlayer,
    podcastId: String,
    preview: Podcast?
) : ViewModel() {

    private val _state = MutableStateFlow<PodcastDetailState>(PodcastDetailState.Loading)
    val state: StateFlow<PodcastDetailState> = _state.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = audioPlayer.state

    private val _effects = Channel<PodcastDetailEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var currentId: String? = podcastId
    private var autoPlayStarted = false
    private val currentPlayback: PlaybackState
        get() = audioPlayer.state.value

    init {
        if (preview != null) {
            val audio = preview.primaryAudio?.let { listOf(it) } ?: emptyList()
            _state.value = PodcastDetailState.Content(
                podcast = preview,
                playback = currentPlayback,
                selectedTab = PodcastDetailTab.NowPlaying,
                contentState = PodcastDetailContentState.Idle,
                audioTracks = audio
            )
            maybeAutoPlay(
                audioTracks = audio,
                primary = preview.primaryAudio
            )
        } else {
            loadFullDetail(podcastId)
        }
    }

    fun onIntent(intent: PodcastDetailIntent) {
        when (intent) {
            is PodcastDetailIntent.SelectTab -> selectTab(intent.tab)
            PodcastDetailIntent.Retry -> currentId?.let { loadFullDetail(it) }
            PodcastDetailIntent.RetryContent -> loadContent(force = true)
            is PodcastDetailIntent.DownloadAudio -> _effects.trySend(PodcastDetailEffect.StartDownload(intent.track))
            is PodcastDetailIntent.SeekTo -> seekTo(intent.progress)
            is PodcastDetailIntent.ToggleAudio -> togglePlayback(intent.track)
            PodcastDetailIntent.Back -> {
                audioPlayer.stop()
                _effects.trySend(PodcastDetailEffect.NavigateBack)
            }
        }
    }

    override fun onCleared() {
        audioPlayer.release()
        super.onCleared()
    }

    private fun selectTab(tab: PodcastDetailTab) {
        updateContent { it.copy(selectedTab = tab) }
        if (tab == PodcastDetailTab.Content) {
            loadContent(force = false)
        }
    }

    private fun loadFullDetail(id: String) {
        currentId = id
        val playback = currentPlayback
        val isSamePodcastPlaying = playback.track?.podcastId == id
        val shouldStopPlayback = playback.track != null && !isSamePodcastPlaying
        autoPlayStarted = isSamePodcastPlaying
        viewModelScope.launch {
            if (shouldStopPlayback) {
                audioPlayer.stop()
            }
            _state.value = PodcastDetailState.Loading
            when (val result = repository.getPodcastDetail(id)) {
                is AppResult.Success -> {
                    val detail = result.data
                    _state.value = PodcastDetailState.Content(
                        podcast = detail.toPreview(),
                        playback = currentPlayback,
                        selectedTab = PodcastDetailTab.NowPlaying,
                        contentState = PodcastDetailContentState.Loaded(detail.content),
                        audioTracks = detail.audio
                    )
                    maybeAutoPlay(audioTracks = detail.audio, primary = detail.audio.firstOrNull())
                }

                is AppResult.Failure -> {
                    _state.value = PodcastDetailState.Error(result.error)
                    _effects.trySend(PodcastDetailEffect.ShowError(result.error))
                }
            }
        }
    }

    private fun loadContent(force: Boolean) {
        val contentState = (state.value as? PodcastDetailState.Content)?.contentState ?: return
        if (!force && (contentState is PodcastDetailContentState.Loading || contentState is PodcastDetailContentState.Loaded)) {
            return
        }
        val id = currentId ?: return
        setContentState(PodcastDetailContentState.Loading)
        viewModelScope.launch {
            when (val result = repository.getPodcastDetail(id)) {
                is AppResult.Success -> {
                    val detail = result.data
                    var updatedPodcast: Podcast? = null
                    var audioTracks: List<AudioTrack> = emptyList()
                    updateContent { state ->
                        val merged = state.podcast.merge(detail)
                        val tracks = detail.audio.ifEmpty { state.audioTracks }
                        updatedPodcast = merged
                        audioTracks = tracks
                        state.copy(
                            podcast = merged,
                            contentState = PodcastDetailContentState.Loaded(detail.content),
                            audioTracks = tracks
                        )
                    }
                    maybeAutoPlay(
                        audioTracks = audioTracks,
                        primary = updatedPodcast?.primaryAudio
                    )
                }

                is AppResult.Failure -> {
                    setContentState(PodcastDetailContentState.Error(result.error))
                    _effects.trySend(PodcastDetailEffect.ShowError(result.error))
                }
            }
        }
    }

    private fun togglePlayback(track: AudioTrack) {
        val current = audioPlayer.state.value
        val isSameTrack = current.track?.url == track.url
        when {
            isSameTrack && current.isPlaying -> audioPlayer.pause()
            isSameTrack && current.status == PlaybackStatus.Buffering -> Unit
            else -> audioPlayer.play(track)
        }
    }

    private inline fun updateContent(
        transform: (PodcastDetailState.Content) -> PodcastDetailState.Content
    ) {
        _state.update { state ->
            if (state is PodcastDetailState.Content) {
                transform(state)
            } else {
                state
            }
        }
    }

    private fun setContentState(contentState: PodcastDetailContentState) {
        updateContent { it.copy(contentState = contentState) }
    }

    private fun seekTo(progress: Float) {
        val playback = audioPlayer.state.value
        val duration = playback.durationMs
        if (playback.track != null && duration > 0) {
            val target = (duration * progress).toLong().coerceIn(0L, duration)
            audioPlayer.seekTo(target)
        }
    }

    private fun maybeAutoPlay(
        audioTracks: List<AudioTrack>,
        primary: AudioTrack?
    ) {
        if (autoPlayStarted) return
        val track = audioTracks.firstOrNull() ?: primary ?: return
        val playback = currentPlayback
        val isCurrentTrack = playback.track?.url == track.url
        if (isCurrentTrack && (playback.isPlaying || playback.isBuffering || playback.status == PlaybackStatus.Paused)) {
            autoPlayStarted = true
            return
        }
        autoPlayStarted = true
        audioPlayer.play(track)
    }

    private fun PodcastDetail.toPreview(): Podcast {
        val primary = audio.firstOrNull()
        return Podcast(
            id = id,
            title = title,
            category = category,
            publishedAt = publishedAt,
            summary = summary,
            audioCount = audio.size,
            hasAudio = audio.isNotEmpty(),
            primaryAudio = primary,
            sourceUrl = sourceUrl,
            imageUrl = imageUrl
        )
    }

    private fun Podcast.merge(detail: PodcastDetail): Podcast {
        val primary = detail.audio.firstOrNull() ?: primaryAudio
        return copy(
            title = detail.title,
            category = detail.category,
            publishedAt = detail.publishedAt,
            summary = detail.summary,
            audioCount = detail.audio.size,
            hasAudio = detail.audio.isNotEmpty(),
            primaryAudio = primary,
            sourceUrl = detail.sourceUrl,
            imageUrl = detail.imageUrl
        )
    }

    companion object {
        fun provideFactory(
            repository: PodcastRepository,
            audioPlayer: AudioPlayer,
            podcastId: String,
            preview: Podcast?
        ): ViewModelProvider.Factory {
            return viewModelFactory {
                PodcastDetailViewModel(repository, audioPlayer, podcastId, preview)
            }
        }
    }
}

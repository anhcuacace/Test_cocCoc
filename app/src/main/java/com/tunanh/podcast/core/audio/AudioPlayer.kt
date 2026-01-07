package com.tunanh.podcast.core.audio

import com.tunanh.podcast.domain.model.AudioTrack
import kotlinx.coroutines.flow.StateFlow

enum class PlaybackStatus {
    Idle,
    Buffering,
    Playing,
    Paused,
    Error
}

data class PlaybackState(
    val status: PlaybackStatus = PlaybackStatus.Idle,
    val track: AudioTrack? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessage: String? = null
) {
    val isPlaying: Boolean get() = status == PlaybackStatus.Playing
    val isBuffering: Boolean get() = status == PlaybackStatus.Buffering
    val progress: Float
        get() = if (durationMs > 0) {
            (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
        } else {
            0f
        }
}

interface AudioPlayer {
    val state: StateFlow<PlaybackState>

    fun play(track: AudioTrack)
    fun pause()
    fun seekTo(positionMs: Long)
    fun stop()
    fun release()
}

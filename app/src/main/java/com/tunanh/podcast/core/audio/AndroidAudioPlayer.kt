package com.tunanh.podcast.core.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.tunanh.podcast.domain.model.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AndroidAudioPlayer : AudioPlayer {

    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var currentUrl: String? = null
    private var progressJob: Job? = null

    override fun play(track: AudioTrack) {
        val current = _state.value
        if (current.track?.url == track.url && current.status == PlaybackStatus.Paused) {
            mediaPlayer?.let { player ->
                player.start()
                startProgressUpdates(player)
                updateProgressSnapshot(player)
            }
            _state.update {
                it.copy(
                    status = PlaybackStatus.Playing,
                    errorMessage = null
                )
            }
            return
        }
        prepare(track)
    }

    override fun pause() {
        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            updateProgressSnapshot(player)
            stopProgressUpdates()
            _state.update {
                it.copy(
                    status = PlaybackStatus.Paused,
                    errorMessage = null
                )
            }
        }
    }

    override fun seekTo(positionMs: Long) {
        val player = mediaPlayer ?: return
        val safeDuration = player.safeDuration()
        val target = positionMs.coerceIn(0L, safeDuration)
        runCatching { player.seekTo(target.toInt()) }
        updateProgressSnapshot(player)
    }

    override fun stop() {
        releaseInternal()
        _state.value = PlaybackState()
    }

    override fun release() {
        releaseInternal()
        _state.value = PlaybackState()
        scope.cancel()
    }

    private fun prepare(track: AudioTrack) {
        releaseInternal()
        val player = MediaPlayer()
        mediaPlayer = player
        currentUrl = track.url
        _state.value = PlaybackState(
            status = PlaybackStatus.Buffering,
            track = track,
            positionMs = 0L,
            durationMs = 0L
        )

        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )

        player.setOnPreparedListener {
            if (currentUrl != track.url) return@setOnPreparedListener
            it.start()
            _state.value = PlaybackState(
                status = PlaybackStatus.Playing,
                track = track,
                positionMs = it.safeCurrentPosition(),
                durationMs = it.safeDuration()
            )
            startProgressUpdates(it)
        }

        player.setOnCompletionListener {
            stopProgressUpdates()
            val duration = it.safeDuration()
            _state.value = PlaybackState(
                status = PlaybackStatus.Idle,
                track = track,
                positionMs = duration,
                durationMs = duration
            )
            releaseInternal()
        }

        player.setOnErrorListener { _, what, extra ->
            stopProgressUpdates()
            _state.value = PlaybackState(
                status = PlaybackStatus.Error,
                track = track,
                errorMessage = "Media error $what/$extra"
            )
            releaseInternal()
            true
        }

        player.setOnInfoListener { _, what, _ ->
            when (what) {
                MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
                    _state.update { it.copy(status = PlaybackStatus.Buffering) }
                }

                MediaPlayer.MEDIA_INFO_BUFFERING_END -> {
                    if (player.isPlaying) {
                        _state.update { it.copy(status = PlaybackStatus.Playing) }
                    }
                }
            }
            false
        }

        try {
            player.setDataSource(track.url)
            player.prepareAsync()
        } catch (e: Exception) {
            stopProgressUpdates()
            _state.value = PlaybackState(
                status = PlaybackStatus.Error,
                track = track,
                errorMessage = e.message
            )
            releaseInternal()
        }
    }

    private fun startProgressUpdates(player: MediaPlayer) {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive && player == mediaPlayer) {
                updateProgressSnapshot(player)
                delay(PROGRESS_UPDATE_INTERVAL_MS)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun updateProgressSnapshot(player: MediaPlayer) {
        val position = player.safeCurrentPosition()
        val duration = player.safeDuration()
        _state.update { state ->
            state.copy(
                positionMs = position,
                durationMs = duration
            )
        }
    }

    private fun MediaPlayer.safeCurrentPosition(): Long {
        return runCatching { currentPosition.toLong() }.getOrDefault(0L).coerceAtLeast(0L)
    }

    private fun MediaPlayer.safeDuration(): Long {
        return runCatching { duration.toLong() }.getOrDefault(0L).coerceAtLeast(0L)
    }

    private fun releaseInternal() {
        stopProgressUpdates()
        mediaPlayer?.runCatching { stop() }
        mediaPlayer?.runCatching { reset() }
        mediaPlayer?.runCatching { release() }
        mediaPlayer = null
        currentUrl = null
    }
}

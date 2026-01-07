package com.tunanh.podcast.core.audio

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import com.tunanh.podcast.domain.model.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * AudioPlayer implementation that delegates playback to [AudioService] so
 * controls remain available from the detail screen and notification.
 */
class ServiceAudioPlayer(context: Context) : AudioPlayer {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var audioService: AudioService? = null
    private var isBound = false
    private var pendingTrack: AudioTrack? = null
    private var stateJob: Job? = null

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val serviceBinder = binder as? AudioService.AudioBinder ?: return
            audioService = serviceBinder.service
            isBound = true
            observeServiceState()
            pendingTrack?.let {
                serviceBinder.service.play(it)
                pendingTrack = null
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
            audioService = null
            stateJob?.cancel()
            _state.value = PlaybackState()
        }
    }

    init {
        bindService()
    }

    private fun bindService() {
        val intent = Intent(appContext, AudioService::class.java)
        appContext.bindService(intent, connection, Context.BIND_AUTO_CREATE)
    }

    private fun observeServiceState() {
        val service = audioService ?: return
        stateJob?.cancel()
        stateJob = scope.launch {
            service.state.collectLatest { playback -> _state.value = playback }
        }
    }

    override fun play(track: AudioTrack) {
        val service = audioService
        if (service == null) {
            pendingTrack = track
            if (!isBound) bindService()
            return
        }
        service.play(track)
    }

    override fun pause() {
        audioService?.pause()
    }

    override fun seekTo(positionMs: Long) {
        audioService?.seekTo(positionMs)
    }

    override fun stop() {
        audioService?.stopPlayback()
        _state.value = PlaybackState()
    }

    override fun release() {
        stateJob?.cancel()
        if (isBound) {
            appContext.unbindService(connection)
            isBound = false
        }
        audioService = null
        pendingTrack = null
        _state.value = PlaybackState()
        scope.cancel()
    }
}

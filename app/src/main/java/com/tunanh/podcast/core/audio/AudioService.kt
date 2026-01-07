package com.tunanh.podcast.core.audio

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import com.tunanh.podcast.domain.model.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class AudioService : Service() {

    inner class AudioBinder : Binder() {
        val service: AudioService
            get() = this@AudioService
    }

    private val binder = AudioBinder()
    private val player = AndroidAudioPlayer()
    private val notificationManager by lazy { PlaybackNotificationManager(this) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var notificationJob: Job? = null
    private var lastStatus = PlaybackStatus.Idle

    val state = player.state

    override fun onCreate() {
        super.onCreate()
        notificationManager.ensureChannel()
        observePlayback()
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE -> toggle()
            ACTION_PAUSE -> pause()
            ACTION_STOP -> stopPlayback()
        }
        return START_STICKY
    }

    fun play(track: AudioTrack) {
        player.play(track)
    }

    fun pause() {
        player.pause()
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
    }

    fun stopPlayback() {
        player.stop()
        notificationManager.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun toggle() {
        val track = player.state.value.track ?: return
        if (player.state.value.isPlaying) {
            pause()
        } else {
            play(track)
        }
    }

    private fun observePlayback() {
        notificationJob?.cancel()
        notificationJob = scope.launch {
            player.state.collect { playback ->
                notificationManager.update(playback)
                handleCompletion(playback)
                lastStatus = playback.status
            }
        }
    }

    private fun handleCompletion(playback: PlaybackState) {
        val endedPlayback = lastStatus != PlaybackStatus.Idle &&
                playback.status == PlaybackStatus.Idle &&
                playback.track != null
        if (endedPlayback) {
            notificationManager.cancel()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    override fun onDestroy() {
        notificationJob?.cancel()
        player.release()
        scope.cancel()
        super.onDestroy()
    }
}

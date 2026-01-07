package com.tunanh.podcast.core.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.tunanh.podcast.MainActivity
import com.tunanh.podcast.R

internal class PlaybackNotificationManager(
    private val service: Service
) {
    private var channelCreated = false

    fun ensureChannel() {
        if (channelCreated) return
        val manager = NotificationManagerCompat.from(service)
        val channel = NotificationChannel(
            AUDIO_NOTIFICATION_CHANNEL_ID,
            service.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = service.getString(R.string.notification_channel_description)
        }
        manager.createNotificationChannel(channel)
        channelCreated = true
    }

    fun update(playback: PlaybackState) {
        if (playback.track == null) {
            cancel()
            return
        }
        val notification = buildNotification(playback)
        if (playback.isPlaying || playback.isBuffering) {
            service.startForeground(AUDIO_NOTIFICATION_ID, notification)
        } else {
            NotificationManagerCompat.from(service).notify(AUDIO_NOTIFICATION_ID, notification)
        }
    }

    fun cancel() {
        NotificationManagerCompat.from(service).cancel(AUDIO_NOTIFICATION_ID)
    }

    private fun buildNotification(playback: PlaybackState): Notification {
        val trackTitle = playback.track?.title ?: service.getString(R.string.title_now_playing)
        val description = playback.track?.mimeType ?: service.getString(R.string.app_name)
        val playPauseAction = if (playback.isPlaying) {
            NotificationCompat.Action(
                R.drawable.ic_notification_pause,
                service.getString(R.string.action_pause),
                servicePendingIntent(ACTION_PAUSE)
            )
        } else {
            NotificationCompat.Action(
                R.drawable.ic_notification_play,
                service.getString(R.string.action_play),
                servicePendingIntent(ACTION_TOGGLE)
            )
        }
        val stopAction = NotificationCompat.Action(
            R.drawable.ic_notification_stop,
            service.getString(R.string.action_stop),
            servicePendingIntent(ACTION_STOP)
        )
        return NotificationCompat.Builder(service, AUDIO_NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(trackTitle)
            .setContentText(description)
            .setContentIntent(mainPendingIntent(playback.track?.podcastId))
            .setOnlyAlertOnce(true)
            .setOngoing(playback.isPlaying || playback.isBuffering)
            .addAction(playPauseAction)
            .addAction(stopAction)
            .build()
    }

    private fun mainPendingIntent(podcastId: String?): PendingIntent {
        val intent = Intent(service, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (podcastId != null) {
                putExtra(EXTRA_PODCAST_ID, podcastId)
            }
        }
        return PendingIntent.getActivity(
            service,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun servicePendingIntent(action: String): PendingIntent {
        val intent = Intent(service, AudioService::class.java).apply { this.action = action }
        val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        return PendingIntent.getService(service, action.hashCode(), intent, flags)
    }
}

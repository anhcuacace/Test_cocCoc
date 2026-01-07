package com.tunanh.podcast.presentation.detail

import android.app.DownloadManager
import android.content.Context
import android.os.Environment
import androidx.compose.material3.SnackbarHostState
import androidx.core.net.toUri
import com.tunanh.podcast.R
import com.tunanh.podcast.domain.model.AudioTrack

private const val MIME_MP4 = "mp4"
private const val EXT_M4A = ".m4a"
private const val EXT_MP3 = ".mp3"

internal suspend fun handleDownload(
    context: Context,
    track: AudioTrack,
    snackbarHostState: SnackbarHostState
) {
    val downloadManager = context.getSystemService(DownloadManager::class.java)
    if (downloadManager == null) {
        snackbarHostState.showSnackbar(context.getString(R.string.download_manager_unavailable))
        return
    }
    try {
        val fileName = track.url.substringAfterLast('/').ifBlank {
            val fallbackName = track.title ?: context.getString(R.string.default_audio_filename)
            fallbackName + if (track.mimeType.contains(MIME_MP4)) EXT_M4A else EXT_MP3
        }
        val request = DownloadManager.Request(track.url.toUri())
            .setMimeType(track.mimeType)
            .setTitle(track.title ?: context.getString(R.string.default_audio_title))
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        downloadManager.enqueue(request)
        snackbarHostState.showSnackbar(context.getString(R.string.downloading))
    } catch (e: Exception) {
        snackbarHostState.showSnackbar(context.getString(R.string.download_failed))
    }
}

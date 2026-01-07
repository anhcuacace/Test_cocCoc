package com.tunanh.podcast.data.remote.http

import android.content.Context
import android.net.http.HttpResponseCache
import android.util.Log
import java.io.File
import java.io.IOException
import java.net.ResponseCache

object HttpCache {
    fun install(context: Context, sizeMb: Long = HttpConfig.HTTP_CACHE_SIZE_MB) {
        val cacheDir = File(context.cacheDir, HttpConfig.HTTP_CACHE_DIR)
        if (ResponseCache.getDefault() is HttpResponseCache) return
        try {
            HttpResponseCache.install(cacheDir, sizeMb * 1024 * 1024)
        } catch (e: IOException) {
            Log.w("HttpCache", "Unable to install HTTP cache: ${e.message}")
        }
    }
}

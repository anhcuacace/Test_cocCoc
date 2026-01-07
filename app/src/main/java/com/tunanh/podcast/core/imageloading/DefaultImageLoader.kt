package com.tunanh.podcast.core.imageloading

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapFactory.Options
import android.util.LruCache
import com.tunanh.podcast.core.IoDispatcher
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class DefaultImageLoader(
    private val ioDispatcher: IoDispatcher
) : ImageLoader {

    private val cache: LruCache<String, Bitmap> by lazy {
        val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024).toInt()
        val cacheSizeKb = maxMemoryKb / DEFAULT_CACHE_DIVISOR
        object : LruCache<String, Bitmap>(cacheSizeKb) {
            override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
        }
    }

    override suspend fun load(url: String, size: ImageSize?): Bitmap? = withContext(ioDispatcher.io) {
        val key = cacheKey(url, size)
        synchronized(cache) {
            cache.get(key)
        }?.let { return@withContext it }

        val bitmap = fetchBitmap(url, size) ?: return@withContext null
        synchronized(cache) {
            cache.put(key, bitmap)
        }
        bitmap
    }

    private fun fetchBitmap(url: String, size: ImageSize?): Bitmap? {
        val connection = open(url)
        return try {
            val status = connection.responseCode
            if (status !in 200..299) return null
            val bytes = connection.inputStream.use { it.readBytes() }
            decodeBitmap(bytes, size)
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }

    private fun open(url: String): HttpURLConnection {
        return (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = HTTP_GET
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = true
            useCaches = true
            setRequestProperty(HEADER_ACCEPT, CONTENT_TYPE_IMAGE)
        }
    }

    private fun decodeBitmap(bytes: ByteArray, size: ImageSize?): Bitmap? {
        if (size == null) {
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }
        val target = normalizeSize(size)
        val options = Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        options.inSampleSize = calculateInSampleSize(options, target.widthPx, target.heightPx)
        options.inJustDecodeBounds = false
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }

    private fun calculateInSampleSize(options: Options, reqWidth: Int, reqHeight: Int): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            var halfHeight = height / 2
            var halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun normalizeSize(size: ImageSize): ImageSize {
        return ImageSize(
            widthPx = size.widthPx.coerceIn(1, MAX_DIMENSION_PX),
            heightPx = size.heightPx.coerceIn(1, MAX_DIMENSION_PX)
        )
    }

    private fun cacheKey(url: String, size: ImageSize?): String {
        return if (size == null) url else "$url#${size.widthPx}x${size.heightPx}"
    }

    companion object {
        private const val DEFAULT_CACHE_DIVISOR = 8
        private const val MAX_DIMENSION_PX = 4096
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 10_000
        private const val HTTP_GET = "GET"
        private const val HEADER_ACCEPT = "Accept"
        private const val CONTENT_TYPE_IMAGE = "image/*"
    }
}

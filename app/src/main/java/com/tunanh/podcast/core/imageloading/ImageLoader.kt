package com.tunanh.podcast.core.imageloading

import android.graphics.Bitmap

data class ImageSize(
    val widthPx: Int,
    val heightPx: Int
)

interface ImageLoader {
    suspend fun load(url: String, size: ImageSize? = null): Bitmap?
}

package com.tunanh.podcast.presentation.common

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tunanh.podcast.core.imageloading.ImageLoader
import com.tunanh.podcast.core.imageloading.ImageSize

val LocalImageLoader = staticCompositionLocalOf<ImageLoader> {
    error("ImageLoader not provided")
}

private sealed interface ImageLoadState {
    data object Loading : ImageLoadState
    data class Success(val bitmap: Bitmap) : ImageLoadState
    data object Error : ImageLoadState
}

@Composable
fun RemoteImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    showLoadingIndicator: Boolean = false,
    placeholderColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    val isPreview = LocalInspectionMode.current
    BoxWithConstraints(
        modifier = modifier.background(placeholderColor),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl.isNullOrBlank() || isPreview) {
            ImagePlaceholder(modifier = modifier, placeholderColor = placeholderColor, size = maxWidth / 4)
            return@BoxWithConstraints
        }

        val imageLoader = LocalImageLoader.current


        val density = LocalDensity.current
        val size = targetSize(maxWidth, maxHeight, density)

        val state by produceState<ImageLoadState>(
            initialValue = ImageLoadState.Loading,
            key1 = imageUrl,
            key2 = size
        ) {
            val bitmap = runCatching { imageLoader.load(imageUrl, size) }.getOrNull()
            value = if (bitmap == null) ImageLoadState.Error else ImageLoadState.Success(bitmap)
        }

        when (val current = state) {
            ImageLoadState.Loading -> {
                if (showLoadingIndicator) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    PlaceholderIcon(
                        modifier = Modifier.size(
                            maxWidth / 4
                        )
                    )
                }
            }

            ImageLoadState.Error -> {
                Icon(
                    modifier = Modifier.size(
                        maxWidth / 4
                    ),
                    imageVector = Icons.Default.BrokenImage,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is ImageLoadState.Success -> {
                Image(
                    bitmap = current.bitmap.asImageBitmap(),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale
                )
            }
        }
    }
}

@Composable
private fun ImagePlaceholder(
    modifier: Modifier = Modifier,
    size: Dp,
    placeholderColor: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Box(
        modifier = modifier.background(placeholderColor),
        contentAlignment = Alignment.Center
    ) {
        PlaceholderIcon(modifier = Modifier.size(size = size))
    }
}

private fun targetSize(
    maxWidth: Dp,
    maxHeight: Dp,
    density: androidx.compose.ui.unit.Density
): ImageSize? {
    if (maxWidth == Dp.Infinity || maxHeight == Dp.Infinity) return null
    val widthPx = with(density) { maxWidth.roundToPx() }
    val heightPx = with(density) { maxHeight.roundToPx() }
    if (widthPx <= 0 || heightPx <= 0) return null
    return ImageSize(widthPx, heightPx)
}

@Composable
private fun PlaceholderIcon(modifier: Modifier = Modifier) {
    Icon(
        modifier = modifier,
        imageVector = Icons.Default.Image,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

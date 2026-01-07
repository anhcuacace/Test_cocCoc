package com.tunanh.podcast.presentation.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration

val LocalPodcastTypography = staticCompositionLocalOf<PodcastTypography> {
    error("No PodcastTypography provided")
}

const val DesignWidthPx = 360f

@Composable
fun PodcastTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    designWidthPx: Float = DesignWidthPx,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val scale = remember(screenWidthDp, designWidthPx) {
        (screenWidthDp / designWidthPx).also { currentScreenScale = it }
    }
    val typography = remember(scale) { PodcastTypography.create(scale) }
    val colors = remember { PodcastColors() }

    CompositionLocalProvider(
        LocalScreenScale provides scale,
        LocalPodcastTypography provides typography,
        LocalPodcastColors provides colors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(),
            content = content
        )
    }
}

package com.tunanh.podcast.presentation.design

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class PodcastColors(
    val background: Color = Color(0xFFF6F6F8),
    val surface: Color = Color(0xFFFFFFFF),
    val chipSelected: Color = Color(0xFFA0234F),
    val chipUnselected: Color = Color(0xFFE6E6EC),
    val title: Color = Color(0xFF111827),
    val muted: Color = Color(0xFF6B7280),
    val accent: List<Color> = listOf(
        Color(0xFFA0234F),
        Color(0xFFEE6B2F),
        Color(0xFF2563EB),
        Color(0xFF10B981),
        Color(0xFFF59E0B)
    ),
    val danger: Color = Color(0xFFE11D48),
    val bottomBar: Color = Color(0xFFFFFFFF)
)

val LocalPodcastColors = staticCompositionLocalOf { PodcastColors() }

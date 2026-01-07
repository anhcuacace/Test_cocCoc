package com.tunanh.podcast.presentation.design

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

data class TitleTypography(
    val semiBold: TextStyle,
    val medium: TextStyle,
    val regular: TextStyle,
)

class PodcastTypography(
    val title1: TitleTypography,
    val title2: TitleTypography,
    val title3: TitleTypography,
    val headline: TitleTypography,
    val body: TitleTypography,
    val caption1: TitleTypography,
    val caption2: TitleTypography,
) {
    companion object {
        fun create(scale: Float, fontFamily: FontFamily = FontFamily.Default): PodcastTypography {
            fun textStyle(weight: FontWeight, size: Float, lineHeight: Float) = TextStyle(
                fontSize = (size * scale).sp,
                lineHeight = (lineHeight * scale).sp,
                fontWeight = weight,
                fontFamily = fontFamily,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.None
                )
            )

            fun titleGroup(size: Float, lineHeight: Float) = TitleTypography(
                semiBold = textStyle(FontWeight.SemiBold, size, lineHeight),
                medium = textStyle(FontWeight.Medium, size, lineHeight),
                regular = textStyle(FontWeight.Normal, size, lineHeight),
            )

            return PodcastTypography(
                title1 = titleGroup(24f, 30f),
                title2 = titleGroup(20f, 26f),
                title3 = titleGroup(18f, 24f),
                headline = titleGroup(16f, 22f),
                body = titleGroup(14f, 20f),
                caption1 = titleGroup(12f, 18f),
                caption2 = titleGroup(11f, 16f),
            )
        }
    }
}

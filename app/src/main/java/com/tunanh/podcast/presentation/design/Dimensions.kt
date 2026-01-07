package com.tunanh.podcast.presentation.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val LocalScreenScale = compositionLocalOf { 1f }
internal var currentScreenScale: Float = 1f

@Composable
fun Number.pxToDp(): Dp {
    return (toFloat() * LocalScreenScale.current).dp
}

fun Number.pxToDpUnsafe(): Dp {
    return (toFloat() * currentScreenScale).dp
}

@Composable
fun Number.pxToSp(): TextUnit {
    return (toFloat() / LocalScreenScale.current).sp
}

fun Number.pxToSpUnsafe(): TextUnit {
    return (toFloat() / currentScreenScale).sp
}

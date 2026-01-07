package com.tunanh.podcast.presentation.design

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

fun Modifier.clickWithoutRipple(onClick: () -> Unit): Modifier = composed {
    this.then(
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    )
}

@Composable
fun rememberDebounceClick(delayMillis: Long = 400L): (() -> Unit) -> () -> Unit {
    val enabled = remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()
    return { action ->
        {
            if (enabled.value) {
                enabled.value = false
                action()
                coroutineScope.launch {
                    delay(delayMillis)
                    enabled.value = true
                }
            }
        }
    }
}

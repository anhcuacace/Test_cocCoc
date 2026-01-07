package com.tunanh.podcast.presentation.detail

internal fun formatMillis(millis: Long): String {
    if (millis <= 0) return "00:00"
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

internal fun splitContent(content: String): List<String> {
    return content
        .replace("\r\n", "\n")
        .split(Regex("\n\\s*\\n"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}

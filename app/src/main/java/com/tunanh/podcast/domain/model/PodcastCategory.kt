package com.tunanh.podcast.domain.model

import java.io.Serializable

sealed class PodcastCategory : Serializable {
    abstract val id: String
    abstract val label: String

    val displayLabel: String
        get() = if (label.isNotBlank()) label else id

    data class Named(
        override val id: String,
        override val label: String
    ) : PodcastCategory()

    data object Unknown : PodcastCategory() {
        override val id: String = ""
        override val label: String = ""
    }

    companion object {
        fun from(id: String?, label: String?): PodcastCategory {
            val safeId = id?.trim().orEmpty()
            val safeLabel = label?.trim().orEmpty()
            if (safeId.isBlank() && safeLabel.isBlank()) return Unknown
            return Named(
                id = if (safeId.isBlank()) safeLabel else safeId,
                label = if (safeLabel.isBlank()) safeId else safeLabel
            )
        }
    }
}

fun PodcastCategory?.idOrNull(): String? {
    return this?.id?.takeIf { it.isNotBlank() }
}

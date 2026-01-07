package com.tunanh.podcast.data.local.db

object PodcastDbContract {
    object PodcastTable {
        const val NAME = "podcasts"

        const val COL_ID = "id"
        const val COL_TITLE = "title"
        const val COL_CATEGORY = "category"
        const val COL_CATEGORY_LABEL = "categoryLabel"
        const val COL_PUBLISHED_AT = "publishedAt"
        const val COL_SUMMARY = "summary"
        const val COL_AUDIO_COUNT = "audioCount"
        const val COL_HAS_AUDIO = "hasAudio"
        const val COL_PRIMARY_AUDIO_URL = "primaryAudioUrl"
        const val COL_PRIMARY_AUDIO_MIME = "primaryAudioMimeType"
        const val COL_PRIMARY_AUDIO_TITLE = "primaryAudioTitle"
        const val COL_SOURCE_URL = "sourceUrl"
        const val COL_IMAGE_URL = "imageUrl"
        const val COL_CONTENT = "content"
        const val COL_UPDATED_AT = "updatedAt"

        val PROJECTION = arrayOf(
            COL_ID,
            COL_TITLE,
            COL_CATEGORY,
            COL_CATEGORY_LABEL,
            COL_PUBLISHED_AT,
            COL_SUMMARY,
            COL_AUDIO_COUNT,
            COL_HAS_AUDIO,
            COL_PRIMARY_AUDIO_URL,
            COL_PRIMARY_AUDIO_MIME,
            COL_PRIMARY_AUDIO_TITLE,
            COL_SOURCE_URL,
            COL_IMAGE_URL,
            COL_CONTENT,
        )
    }

    object AudioTable {
        const val NAME = "audio_tracks"

        const val COL_PODCAST_ID = "podcastId"
        const val COL_URL = "url"
        const val COL_MIME_TYPE = "mimeType"
        const val COL_TITLE = "title"

        val PROJECTION = arrayOf(
            COL_PODCAST_ID,
            COL_URL,
            COL_MIME_TYPE,
            COL_TITLE
        )
    }

    object CategoryTable {
        const val NAME = "categories"

        const val COL_ID = "id"
        const val COL_LABEL = "label"

        val PROJECTION = arrayOf(
            COL_ID,
            COL_LABEL
        )
    }
}

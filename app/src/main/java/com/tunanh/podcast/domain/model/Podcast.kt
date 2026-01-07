package com.tunanh.podcast.domain.model

import java.io.Serializable

data class AudioTrack(
    val url: String,
    val mimeType: String,
    val title: String?,
    val podcastId: String
) : Serializable

data class Podcast(
    val id: String,
    val title: String,
    val category: PodcastCategory,
    val publishedAt: String,
    val summary: String,
    val audioCount: Int,
    val hasAudio: Boolean,
    val primaryAudio: AudioTrack?,
    val sourceUrl: String,
    val imageUrl: String?
) : Serializable

data class Pagination(
    val page: Int,
    val pageSize: Int,
    val total: Int,
    val totalPages: Int
)

data class PodcastPage(
    val items: List<Podcast>,
    val categories: List<PodcastCategory>,
    val pagination: Pagination
)

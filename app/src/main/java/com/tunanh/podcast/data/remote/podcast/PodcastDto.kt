package com.tunanh.podcast.data.remote.podcast

data class AudioDto(
    val url: String,
    val mimeType: String,
    val title: String?
)

data class PodcastSummaryDto(
    val id: String,
    val title: String,
    val category: String,
    val categoryLabel: String,
    val publishedAt: String,
    val summary: String,
    val audioCount: Int,
    val hasAudio: Boolean,
    val primaryAudio: AudioDto?,
    val sourceUrl: String,
    val imageUrl: String?
)

data class PaginationDto(
    val page: Int,
    val pageSize: Int,
    val total: Int,
    val totalPages: Int
)

data class PodcastListResponse(
    val items: List<PodcastSummaryDto>,
    val categories: List<CategoryMetaDto>,
    val pagination: PaginationDto
)

data class PodcastDetailDto(
    val id: String,
    val title: String,
    val category: String,
    val categoryLabel: String,
    val publishedAt: String,
    val summary: String,
    val content: String,
    val audio: List<AudioDto>,
    val sourceUrl: String,
    val imageUrl: String?
)

data class CategoryMetaDto(
    val id: String,
    val label: String
)

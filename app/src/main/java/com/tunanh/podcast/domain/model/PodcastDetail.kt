package com.tunanh.podcast.domain.model

data class PodcastDetail(
    val id: String,
    val title: String,
    val category: PodcastCategory,
    val publishedAt: String,
    val summary: String,
    val content: String,
    val audio: List<AudioTrack>,
    val sourceUrl: String,
    val imageUrl: String?
)

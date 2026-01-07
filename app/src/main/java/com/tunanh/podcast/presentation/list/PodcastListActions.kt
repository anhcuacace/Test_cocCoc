package com.tunanh.podcast.presentation.list

import androidx.compose.runtime.Stable
import com.tunanh.podcast.domain.model.Podcast
import com.tunanh.podcast.domain.model.PodcastCategory

@Stable
data class PodcastListActions(
    val onPodcastClick: (Podcast) -> Unit,
    val onLoadMore: () -> Unit,
    val onSelectCategory: (PodcastCategory?) -> Unit,
    val onMenu: () -> Unit,
    val onSearch: () -> Unit,
    val onNotification: () -> Unit
)

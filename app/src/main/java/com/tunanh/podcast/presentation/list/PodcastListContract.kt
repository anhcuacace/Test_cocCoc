package com.tunanh.podcast.presentation.list

import com.tunanh.podcast.domain.model.AppError
import com.tunanh.podcast.domain.model.Podcast
import com.tunanh.podcast.domain.model.PodcastCategory

sealed interface PodcastListState {
    data object Loading : PodcastListState
    data class Content(
        val items: List<Podcast>,
        val itemsByCategory: Map<String?, List<Podcast>>,
        val categories: List<PodcastCategory>,
        val selectedCategory: PodcastCategory?,
        val page: Int,
        val canLoadMore: Boolean,
        val isAppending: Boolean
    ) : PodcastListState

    data class Error(val error: AppError) : PodcastListState
}

sealed interface PodcastListIntent {
    data object LoadInitial : PodcastListIntent
    data object Retry : PodcastListIntent
    data class SelectCategory(val category: PodcastCategory?) : PodcastListIntent
    data object LoadMore : PodcastListIntent
    data class OpenDetail(val podcast: Podcast) : PodcastListIntent
}

sealed interface PodcastListEffect {
    data class NavigateToDetail(val podcast: Podcast) : PodcastListEffect
    data class ShowError(val error: AppError) : PodcastListEffect
}

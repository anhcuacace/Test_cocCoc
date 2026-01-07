package com.tunanh.podcast.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tunanh.podcast.core.AppResult
import com.tunanh.podcast.domain.model.AppError
import com.tunanh.podcast.domain.model.Podcast
import com.tunanh.podcast.domain.model.PodcastCategory
import com.tunanh.podcast.domain.model.PodcastPage
import com.tunanh.podcast.domain.repo.PodcastRepository
import com.tunanh.podcast.presentation.common.viewModelFactory
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class PodcastListViewModel(
    private val repository: PodcastRepository
) : ViewModel() {

    private val pageSize = DefaultPageSize
    private var currentCategory: PodcastCategory? = null
    private var currentPage = FirstPage
    private val contentCache = mutableMapOf<PodcastCategory?, PodcastListState.Content>()

    private val _state = MutableStateFlow<PodcastListState>(PodcastListState.Loading)
    val state: StateFlow<PodcastListState> = _state.asStateFlow()

    private val _effects = Channel<PodcastListEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        load(reset = true)
    }

    fun onIntent(intent: PodcastListIntent) {
        when (intent) {
            PodcastListIntent.LoadInitial -> load(reset = true)
            PodcastListIntent.Retry -> load(reset = true)
            is PodcastListIntent.SelectCategory -> {
                val nextCategory = intent.category
                if (nextCategory?.id != currentCategory?.id) {
                    currentCategory = nextCategory
                    val cached = contentCache[nextCategory]
                    if (cached != null) {
                        _state.value = cached
                    } else {
                        val current = _state.value as? PodcastListState.Content
                        if (current != null) {
                            _state.value = current.copy(
                                items = emptyList(),
                                selectedCategory = nextCategory,
                                page = FirstPage,
                                canLoadMore = true,
                                isAppending = true
                            )
                        }
                    }
                    load(reset = true)
                }
            }
            PodcastListIntent.LoadMore -> loadMore()
            is PodcastListIntent.OpenDetail -> {
                _effects.trySend(PodcastListEffect.NavigateToDetail(intent.podcast))
            }
        }
    }

    private fun load(reset: Boolean) {
        val currentContent = state.value as? PodcastListState.Content
        if (!reset && currentContent == null) return
        val existingItems = if (reset) emptyList() else currentContent?.items.orEmpty()
        val nextPage = if (reset) FirstPage else currentPage + 1
        setLoadingState(currentContent)

        viewModelScope.launch {
            if (!reset && state.value !is PodcastListState.Content) return@launch
            when (val result = repository.getPodcasts(nextPage, pageSize, currentCategory)) {
                is AppResult.Success -> {
                    handleLoadSuccess(reset, existingItems, result.data)
                }

                is AppResult.Failure -> {
                    handleLoadFailure(reset, result.error)
                }
            }
        }
    }

    private fun setLoadingState(currentContent: PodcastListState.Content?) {
        _state.value = currentContent?.copy(isAppending = true) ?: PodcastListState.Loading
    }

    private fun handleLoadSuccess(
        reset: Boolean,
        existingItems: List<Podcast>,
        pageData: PodcastPage
    ) {
        currentPage = pageData.pagination.page
        val canLoadMore = pageData.pagination.page < pageData.pagination.totalPages
        val formattedPageItems = pageData.items.map { it.withDateOnlyPublishedAt() }
        val newItems = if (reset) formattedPageItems else existingItems + formattedPageItems
        val orderedCategories = orderCategories(pageData.categories)
        val content = PodcastListState.Content(
            items = newItems,
            itemsByCategory = buildItemsByCategoryMap(currentCategory, newItems),
            categories = orderedCategories,
            selectedCategory = currentCategory,
            page = currentPage,
            canLoadMore = canLoadMore,
            isAppending = false
        )
        contentCache[currentCategory] = content
        _state.value = content
    }

    private fun handleLoadFailure(reset: Boolean, error: AppError) {
        if (reset) {
            _state.value = PodcastListState.Error(error)
        } else {
            val current = _state.value
            if (current is PodcastListState.Content) {
                _state.value = current.copy(isAppending = false)
            }
            _effects.trySend(PodcastListEffect.ShowError(error))
        }
    }

    private fun loadMore() {
        val current = _state.value
        if (current !is PodcastListState.Content) return
        if (!current.canLoadMore || current.isAppending) return
        load(reset = false)
    }

    private fun orderCategories(categories: List<PodcastCategory>): List<PodcastCategory> {
        val (newOnes, others) = categories.partition { it.id.equals("new", ignoreCase = true) }
        return buildList {
            addAll(newOnes.take(1))
            addAll(others)
        }
    }

    private fun buildItemsByCategoryMap(
        currentCategory: PodcastCategory?,
        newItems: List<Podcast>
    ): Map<String?, List<Podcast>> {
        val map = mutableMapOf<String?, List<Podcast>>()
        contentCache.forEach { (cat, cachedContent) ->
            map[cat?.id] = cachedContent.items
        }
        map[currentCategory?.id] = newItems
        return map
    }

    private fun Podcast.withDateOnlyPublishedAt(): Podcast {
        val dateOnly = publishedAt.substringBefore("T").ifEmpty { publishedAt }
        return if (dateOnly == publishedAt) this else copy(publishedAt = dateOnly)
    }

    companion object {
        private const val FirstPage = 1
        private const val DefaultPageSize = 20

        fun provideFactory(repository: PodcastRepository): ViewModelProvider.Factory {
            return viewModelFactory { PodcastListViewModel(repository) }
        }
    }
}

package com.tunanh.podcast.presentation.list

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.times
import com.tunanh.podcast.R
import com.tunanh.podcast.domain.model.AppError
import com.tunanh.podcast.domain.model.Podcast
import com.tunanh.podcast.domain.model.PodcastCategory
import com.tunanh.podcast.presentation.common.RemoteImage
import com.tunanh.podcast.presentation.common.toMessage
import com.tunanh.podcast.presentation.design.LocalPodcastColors
import com.tunanh.podcast.presentation.design.LocalPodcastTypography
import com.tunanh.podcast.presentation.design.pxToDp
import com.tunanh.podcast.presentation.design.rememberDebounceClick
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
internal fun TopBar(
    modifier: Modifier = Modifier,
    onMenu: () -> Unit,
    onSearch: () -> Unit,
    onNotification: () -> Unit,
    barAlpha: Float
) {
    val colors = LocalPodcastColors.current
    val typography = LocalPodcastTypography.current
    val iconAlpha = barAlpha.coerceIn(0f, 1f)
    val debounceClick = rememberDebounceClick()

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.align(Alignment.Center),
        ) {
            if (iconAlpha > 0f) {
                Spacer(modifier = Modifier.weight(iconAlpha))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (iconAlpha > 0f) {
                    val labelHeight = with(LocalDensity.current) {
                        typography.caption1.semiBold.lineHeight.toDp() * iconAlpha
                    }
                    Box(
                        modifier = Modifier.height(labelHeight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(id = R.string.label_publisher),
                            color = colors.title.copy(alpha = iconAlpha),
                            style = typography.caption1.semiBold,
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconAlpha
                                scaleY = iconAlpha
                                alpha = iconAlpha
                            }
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.title_podcast),
                    color = colors.title,
                    style = typography.title2.semiBold
                )
            }
            Spacer(modifier = Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier
                    .size(iconAlpha * 44.pxToDp())
                    .alpha(alpha = iconAlpha),
                color = colors.surface,
                shape = RoundedCornerShape(12.pxToDp()),
                onClick = debounceClick(onMenu)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Menu,
                        contentDescription = null,
                        tint = colors.title
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.pxToDp() * iconAlpha)) {
                Surface(
                    modifier = Modifier
                        .size((44 * iconAlpha).coerceAtLeast(24f).pxToDp()),
                    color = colors.surface,
                    shape = RoundedCornerShape((12 * iconAlpha).coerceAtLeast(6f).pxToDp()),
                    onClick = debounceClick(onSearch)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = colors.title,
                            modifier =
                                Modifier.size((24 * iconAlpha).coerceAtLeast(12f).pxToDp())
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .size(iconAlpha * 44.pxToDp())
                        .alpha(alpha = iconAlpha),
                    color = colors.surface,
                    shape = RoundedCornerShape(12.pxToDp()),
                    onClick = debounceClick(onNotification)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            tint = colors.title
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 8.pxToDp(), top = 8.pxToDp())
                                .size(8.pxToDp())
                                .clip(CircleShape)
                                .background(colors.danger)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun CategoryRow(
    modifier: Modifier = Modifier,
    categories: List<PodcastCategory?>,
    selected: PodcastCategory?,
    onSelected: (PodcastCategory?) -> Unit,
    barAlpha: Float,
    listState: LazyListState
) {
    val colors = LocalPodcastColors.current
    val typography = LocalPodcastTypography.current
    val debounceClick = rememberDebounceClick()

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.pxToDp()),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.pxToDp()),
        state = listState
    ) {
        itemsIndexed(
            categories,
            key = { _, category -> category?.id ?: "all" }
        ) { _, category ->
            val label = category?.displayLabel ?: stringResource(id = R.string.category_all)
            val isSelected = category?.id == selected?.id
            val background = if (isSelected) colors.chipSelected else colors.chipUnselected
            val textColor = if (isSelected) colors.surface else colors.title
            Surface(
                onClick = debounceClick { onSelected(category) },
                color = background,
                shape = RoundedCornerShape(18.pxToDp())
            ) {
                Text(
                    text = label,
                    color = textColor,
                    modifier = Modifier.padding(horizontal = 14.pxToDp(), vertical = (10 * barAlpha).coerceAtLeast(8f).pxToDp()),
                    style = typography.caption1.semiBold
                )
            }
        }
    }
}

@Composable
internal fun HeaderPinned(
    categories: List<PodcastCategory?>,
    selectedCategory: PodcastCategory?,
    actions: PodcastListActions,
    collapseFraction: Float,
    categoryListState: LazyListState,
    modifier: Modifier = Modifier
) {
    val colors = LocalPodcastColors.current
    val clamped = collapseFraction.coerceIn(0f, 1f)
    val barAlpha = (1f - clamped).coerceIn(0f, 1f)
    val spacing = (barAlpha * 12).coerceAtLeast(4f).pxToDp()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background),
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        TopBar(
            onMenu = actions.onMenu,
            onSearch = actions.onSearch,
            onNotification = actions.onNotification,
            barAlpha = barAlpha,
            modifier = Modifier.padding(horizontal = 16.pxToDp())
        )
        CategoryRow(
            modifier = Modifier.fillMaxWidth(),
            categories = categories,
            selected = selectedCategory,
            onSelected = actions.onSelectCategory,
            barAlpha = barAlpha,
            listState = categoryListState
        )
        Spacer(modifier = Modifier.height((collapseFraction * 8).pxToDp()))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PodcastFeed(
    state: PodcastListState.Content,
    paddingValues: PaddingValues,
    actions: PodcastListActions
) {
    val colors = LocalPodcastColors.current
    val density = LocalDensity.current

    val categoryPages = remember(state.categories) { listOf<PodcastCategory?>(null) + state.categories }
    val selectedPageIndex = remember(categoryPages, state.selectedCategory) {
        categoryPages.indexOfFirst { it?.id == state.selectedCategory?.id }.takeIf { it >= 0 } ?: 0
    }
    val pagerState = rememberPagerState(
        initialPage = selectedPageIndex,
        pageCount = { categoryPages.size }
    )

    LaunchedEffect(state.selectedCategory?.id, categoryPages.size) {
        val target = categoryPages.indexOfFirst { it?.id == state.selectedCategory?.id }.takeIf { it >= 0 } ?: 0
        if (target != pagerState.currentPage) {
            pagerState.scrollToPage(target)
        }
    }
    LaunchedEffect(pagerState.currentPage, categoryPages.size) {
        val cat = categoryPages.getOrNull(pagerState.currentPage)
        if (cat?.id != state.selectedCategory?.id) {
            actions.onSelectCategory(cat)
        }
    }

    val categoryListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    LaunchedEffect(state.selectedCategory?.id, categoryPages.size) {
        val target = categoryPages.indexOfFirst { it?.id == state.selectedCategory?.id }.takeIf { it >= 0 } ?: 0
        categoryListState.animateScrollToItem(target.coerceAtLeast(0))
    }

    val listStates = remember(state.categories) { mutableStateMapOf<String, LazyListState>() }
    fun listStateFor(category: PodcastCategory?): LazyListState {
        val key = category?.id ?: "all"
        return listStates.getOrPut(key) { LazyListState() }
    }

    val currentPageListState = listStateFor(categoryPages.getOrNull(pagerState.currentPage))
    val collapseRange = 80.pxToDp()
    val collapseRangePx = remember(collapseRange, density) { with(density) { collapseRange.toPx() } }
    val collapseTarget by remember(currentPageListState, collapseRangePx) {
        derivedStateOf {
            when {
                collapseRangePx == 0f -> 0f
                currentPageListState.firstVisibleItemIndex > 0 -> 1f
                else -> (currentPageListState.firstVisibleItemScrollOffset / collapseRangePx).coerceIn(0f, 1f)
            }
        }
    }
    val collapseFraction by animateFloatAsState(
        targetValue = collapseTarget,
        animationSpec = spring(stiffness = 260f, dampingRatio = 0.9f),
        label = "collapse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        HeaderPinned(
            categories = categoryPages,
            selectedCategory = state.selectedCategory,
            actions = actions,
            collapseFraction = collapseFraction,
            categoryListState = categoryListState,
            modifier = Modifier.padding(top = paddingValues.calculateTopPadding())
        )
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            key = { page ->
                val pageCategory = categoryPages.getOrNull(page)
                pageCategory?.id ?: "all"
            },
            beyondViewportPageCount = 3,
            userScrollEnabled = false
        ) { page ->
            val pageCategory = remember(page, categoryPages) { categoryPages.getOrNull(page) }
            val pageItems = if (pageCategory == null) {
                state.itemsByCategory[null] ?: state.items
            } else {
                state.itemsByCategory[pageCategory.id] ?: state.items.filter { it.category.id == pageCategory.id }
            }
            val hero = remember(pageItems) { pageItems.firstOrNull() }
            val remaining = remember(pageItems) { if (pageItems.size > 1) pageItems.drop(1) else emptyList() }
            val listState = remember(pageCategory?.id) { listStateFor(pageCategory) }
            val isSelectedPage = pageCategory?.id == state.selectedCategory?.id
            LaunchedEffect(listState, isSelectedPage, state.canLoadMore, state.isAppending) {
                if (!isSelectedPage) return@LaunchedEffect
                snapshotFlow {
                    val info = listState.layoutInfo
                    val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
                    val total = info.totalItemsCount
                    val hasUserScrolled = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
                    hasUserScrolled && total > 0 && lastVisible >= total - 3
                }.distinctUntilChanged().collect { nearEnd ->
                    if (nearEnd && state.canLoadMore && !state.isAppending) {
                        actions.onLoadMore()
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(16.pxToDp()),
                contentPadding = PaddingValues(
                    bottom = paddingValues.calculateBottomPadding() + 24.pxToDp()
                )
            ) {
                if (isSelectedPage && hero != null) {
                    item(key = "hero") {
                        HighlightCard(podcast = hero, onClick = { actions.onPodcastClick(hero) })
                    }
                }
                if (isSelectedPage && remaining.isEmpty()) {
                    item(key = "empty") { EmptyState() }
                } else if (isSelectedPage) {
                    itemsIndexed(remaining, key = { _, item -> item.id }) { index, podcast ->
                        EpisodeRow(
                            podcast = podcast,
                            accent = colors.accent[index % colors.accent.size],
                            onClick = { actions.onPodcastClick(podcast) }
                        )
                    }
                }
                item(key = "footer") {
                    if (state.isAppending && isSelectedPage) {
                        LoadingInline()
                    } else {
                        Spacer(modifier = Modifier.height(24.pxToDp()))
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightCard(podcast: Podcast, onClick: () -> Unit) {
    val colors = LocalPodcastColors.current
    val typography = LocalPodcastTypography.current
    val debounceClick = rememberDebounceClick()
    Surface(
        onClick = debounceClick(onClick),
        shape = RoundedCornerShape(16.pxToDp()),
        color = colors.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.pxToDp())
            .heightIn(min = 200.pxToDp())
    ) {
        Box {
            RemoteImage(
                imageUrl = podcast.imageUrl,
                contentDescription = podcast.title,
                modifier = Modifier
                    .fillMaxSize()
                    .aspectRatio(1f),
                contentScale = ContentScale.Crop,
                placeholderColor = colors.accent.first()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                colors.title.copy(alpha = 0.85f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.pxToDp()),
                verticalArrangement = Arrangement.spacedBy(8.pxToDp())
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.surface.copy(alpha = 0.9f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.pxToDp()),
                        modifier = Modifier.padding(horizontal = 10.pxToDp(), vertical = 6.pxToDp())
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = colors.chipSelected
                        )
                        Text(
                            text = stringResource(id = R.string.action_play),
                            color = colors.title,
                            style = typography.caption1.medium
                        )
                    }
                }
                Text(
                    text = podcast.title,
                    color = colors.surface,
                    style = typography.title2.semiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = podcast.summary,
                    color = colors.surface.copy(alpha = 0.9f),
                    style = typography.body.regular,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EpisodeRow(podcast: Podcast, accent: Color, onClick: () -> Unit) {
    val colors = LocalPodcastColors.current
    val typography = LocalPodcastTypography.current
    val debounceClick = rememberDebounceClick()
    Surface(
        onClick = debounceClick(onClick),
        shape = RoundedCornerShape(12.pxToDp()),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.pxToDp()),
            horizontalArrangement = Arrangement.spacedBy(12.pxToDp())
        ) {
            RemoteImage(
                imageUrl = podcast.imageUrl,
                contentDescription = podcast.title,
                modifier = Modifier
                    .width(120.pxToDp())
                    .height(86.pxToDp())
                    .clip(RoundedCornerShape(10.pxToDp())),
                contentScale = ContentScale.Crop,
                placeholderColor = accent
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.pxToDp())
            ) {
                Text(
                    text = podcast.title,
                    color = colors.title,
                    style = typography.title3.semiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = podcast.summary,
                    color = colors.muted,
                    style = typography.body.regular,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.pxToDp())
                ) {
                    Text(
                        text = podcast.category.displayLabel,
                        color = colors.chipSelected,
                        style = typography.caption1.semiBold
                    )
                    Spacer(
                        modifier = Modifier
                            .size(4.pxToDp())
                            .clip(CircleShape)
                            .background(colors.muted)
                    )
                    Text(
                        text = podcast.publishedAt,
                        color = colors.muted,
                        style = typography.caption1.medium
                    )
                }
            }
        }
    }
}

@Composable
internal fun LoadingState() {
    val colors = LocalPodcastColors.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = colors.title)
        Spacer(modifier = Modifier.height(12.pxToDp()))
        Text(text = stringResource(id = R.string.state_loading), color = colors.title)
    }
}

@Composable
internal fun LoadingInline() {
    val colors = LocalPodcastColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.pxToDp()),
        horizontalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = colors.title, strokeWidth = 2.pxToDp())
    }
}

@Composable
internal fun EmptyState() {
    val colors = LocalPodcastColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.pxToDp()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(id = R.string.state_empty), color = colors.muted)
    }
}

@Composable
internal fun ErrorState(error: AppError, onRetry: () -> Unit) {
    val colors = LocalPodcastColors.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = error.toMessage(),
            color = colors.title,
            modifier = Modifier.padding(bottom = 12.pxToDp())
        )
        Button(onClick = onRetry) { Text(stringResource(id = R.string.action_retry)) }
    }
}

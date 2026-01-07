package com.tunanh.podcast.presentation.list

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.tunanh.podcast.R
import com.tunanh.podcast.domain.model.Podcast
import com.tunanh.podcast.presentation.common.showError
import com.tunanh.podcast.presentation.design.LocalPodcastColors
import com.tunanh.podcast.presentation.design.pxToDp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun PodcastListScreen(
    viewModel: PodcastListViewModel,
    onNavigateDetail: (Podcast) -> Unit
) {
    val colors = LocalPodcastColors.current
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val comingSoonMessage = stringResource(id = R.string.message_feature_coming_soon)
    val showComingSoon: () -> Unit = remember {
        { scope.launch { snackbarHostState.showSnackbar(comingSoonMessage) } }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                is PodcastListEffect.NavigateToDetail -> onNavigateDetail(effect.podcast)
                is PodcastListEffect.ShowError -> snackbarHostState.showError(context, effect.error)
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets.systemBars
    ) { paddingValues ->
        val horizontalPadding = 16.pxToDp()
        val topPadding = paddingValues.calculateTopPadding()
        val bottomPadding = paddingValues.calculateBottomPadding()
        val contentPadding = remember(topPadding, bottomPadding, horizontalPadding) {
            PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = topPadding,
                bottom = bottomPadding
            )
        }
        val actions = remember {
            PodcastListActions(
                onPodcastClick = { podcast ->
                    viewModel.onIntent(PodcastListIntent.OpenDetail(podcast))
                },
                onLoadMore = { viewModel.onIntent(PodcastListIntent.LoadMore) },
                onSelectCategory = { category ->
                    viewModel.onIntent(PodcastListIntent.SelectCategory(category))
                },
                onMenu = showComingSoon,
                onSearch = showComingSoon,
                onNotification = showComingSoon
            )
        }
        when (val uiState = state) {
            PodcastListState.Loading -> LoadingState()
            is PodcastListState.Error -> ErrorState(uiState.error) {
                viewModel.onIntent(PodcastListIntent.Retry)
            }

            is PodcastListState.Content -> PodcastFeed(
                state = uiState,
                paddingValues = contentPadding,
                actions = actions
            )
        }
    }
}

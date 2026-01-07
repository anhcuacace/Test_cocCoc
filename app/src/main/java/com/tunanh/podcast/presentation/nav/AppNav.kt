package com.tunanh.podcast.presentation.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tunanh.podcast.di.AppContainer
import com.tunanh.podcast.domain.model.Podcast
import com.tunanh.podcast.presentation.detail.PodcastDetailScreen
import com.tunanh.podcast.presentation.detail.PodcastDetailViewModel
import com.tunanh.podcast.presentation.list.PodcastListScreen
import com.tunanh.podcast.presentation.list.PodcastListViewModel

@Composable
fun AppNav(
    container: AppContainer,
    startDetailId: String? = null,
    onConsumeStartDetail: () -> Unit = {}
) {
    val navController = rememberNavController()

    LaunchedEffect(startDetailId) {
        if (!startDetailId.isNullOrBlank()) {
            navController.navigate(AppDestination.Detail.createRoute(startDetailId)) {
                popUpTo(AppDestination.List.route)
                launchSingleTop = true
            }
            onConsumeStartDetail()
        }
    }

    NavHost(navController = navController, startDestination = AppDestination.List.route) {
        composable(AppDestination.List.route) {
            val listViewModel: PodcastListViewModel = viewModel(
                factory = PodcastListViewModel.provideFactory(container.podcastRepository)
            )
            PodcastListScreen(
                viewModel = listViewModel,
                onNavigateDetail = { podcast ->
                    navController.currentBackStackEntry?.savedStateHandle?.set(AppDestination.Detail.PREVIEW_KEY, podcast)
                    navController.navigate(AppDestination.Detail.createRoute(podcast.id))
                }
            )
        }

        composable(
            route = AppDestination.Detail.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val podcastId = backStackEntry.arguments?.getString("id") ?: return@composable
            val preview = navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<Podcast>(AppDestination.Detail.PREVIEW_KEY)
            val detailViewModel: PodcastDetailViewModel = viewModel(
                factory = PodcastDetailViewModel.provideFactory(
                    repository = container.podcastRepository,
                    audioPlayer = container.audioPlayer,
                    podcastId = podcastId,
                    preview = preview
                )
            )
            PodcastDetailScreen(
                viewModel = detailViewModel,
                onBack = { navController.navigateUp() }
            )
        }
    }
}

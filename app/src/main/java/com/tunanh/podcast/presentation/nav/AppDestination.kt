package com.tunanh.podcast.presentation.nav

sealed class AppDestination(val route: String) {
    data object List : AppDestination("list")
    data object Detail : AppDestination("detail/{id}") {
        const val PREVIEW_KEY = "podcast_preview"
        fun createRoute(id: String) = "detail/$id"
    }
}

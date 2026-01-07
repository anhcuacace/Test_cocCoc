package com.tunanh.podcast.domain.repo

import com.tunanh.podcast.core.AppResult
import com.tunanh.podcast.domain.model.PodcastCategory
import com.tunanh.podcast.domain.model.PodcastDetail
import com.tunanh.podcast.domain.model.PodcastPage

interface PodcastRepository {
    suspend fun getPodcasts(
        page: Int,
        pageSize: Int,
        category: PodcastCategory? = null
    ): AppResult<PodcastPage>
    suspend fun getPodcastDetail(id: String): AppResult<PodcastDetail>
}

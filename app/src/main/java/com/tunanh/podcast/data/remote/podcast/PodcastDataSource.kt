package com.tunanh.podcast.data.remote.podcast

interface PodcastDataSource {
    suspend fun getPodcasts(
        page: Int,
        pageSize: Int,
        categoryId: String?
    ): RemoteResult<PodcastListResponse>

    suspend fun getPodcastDetail(id: String): RemoteResult<PodcastDetailDto>
}

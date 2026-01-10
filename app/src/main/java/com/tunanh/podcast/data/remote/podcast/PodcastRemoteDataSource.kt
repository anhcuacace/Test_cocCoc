package com.tunanh.podcast.data.remote.podcast

import com.tunanh.podcast.data.remote.http.ApiResult
import com.tunanh.podcast.data.remote.http.NetworkError

class PodcastRemoteDataSource(
    private val api: PodcastApi,
    private val parser: PodcastJsonParser
) : PodcastDataSource {
    override suspend fun getPodcasts(
        page: Int,
        pageSize: Int,
        categoryId: String?
    ): RemoteResult<PodcastListResponse> {
        return when (val result = api.getPodcasts(page, pageSize, categoryId)) {
            is ApiResult.Success -> runCatching {
                parser.parseList(result.response.body)
            }.fold(
                onSuccess = { RemoteResult.Success(it) },
                onFailure = { RemoteResult.Failure(NetworkError.Parsing(it.message)) }
            )

            is ApiResult.Failure -> RemoteResult.Failure(result.error)
        }
    }

    override suspend fun getPodcastDetail(id: String): RemoteResult<PodcastDetailDto> {
        return when (val result = api.getPodcastDetail(id)) {
            is ApiResult.Success -> runCatching {
                parser.parseDetail(result.response.body)
            }.fold(
                onSuccess = { RemoteResult.Success(it) },
                onFailure = { RemoteResult.Failure(NetworkError.Parsing(it.message)) }
            )

            is ApiResult.Failure -> RemoteResult.Failure(result.error)
        }
    }
}

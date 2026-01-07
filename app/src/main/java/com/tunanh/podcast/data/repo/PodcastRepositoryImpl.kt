package com.tunanh.podcast.data.repo

import android.util.Log
import com.tunanh.podcast.core.AppResult
import com.tunanh.podcast.data.local.PodcastLocalDataSource
import com.tunanh.podcast.data.remote.http.NetworkError
import com.tunanh.podcast.data.remote.podcast.AudioDto
import com.tunanh.podcast.data.remote.podcast.PodcastDetailDto
import com.tunanh.podcast.data.remote.podcast.PodcastListResponse
import com.tunanh.podcast.data.remote.podcast.PodcastRemoteDataSource
import com.tunanh.podcast.data.remote.podcast.PodcastSummaryDto
import com.tunanh.podcast.data.remote.podcast.RemoteResult
import com.tunanh.podcast.domain.model.AppError
import com.tunanh.podcast.domain.model.AudioTrack
import com.tunanh.podcast.domain.model.Pagination
import com.tunanh.podcast.domain.model.Podcast
import com.tunanh.podcast.domain.model.PodcastCategory
import com.tunanh.podcast.domain.model.PodcastDetail
import com.tunanh.podcast.domain.model.PodcastPage
import com.tunanh.podcast.domain.model.idOrNull
import com.tunanh.podcast.domain.repo.PodcastRepository

class PodcastRepositoryImpl(
    private val remoteDataSource: PodcastRemoteDataSource,
    private val localDataSource: PodcastLocalDataSource
) : PodcastRepository {
    override suspend fun getPodcasts(
        page: Int,
        pageSize: Int,
        category: PodcastCategory?
    ): AppResult<PodcastPage> {
        val categoryId = category.idOrNull()
        return when (val result = remoteDataSource.getPodcasts(page, pageSize, categoryId)) {
            is RemoteResult.Success -> {
                val pageData = result.data.toDomain()
                runCatching { localDataSource.cachePodcastSummaries(pageData.items, pageData.categories) }
                    .onFailure { error ->
                        Log.w(LogTag, "Failed to cache podcast list page=${pageData.pagination.page}", error)
                    }
                AppResult.Success(pageData)
            }

            is RemoteResult.Failure -> {
                val cached = localDataSource.getPodcastPage(page, pageSize, categoryId)
                if (cached != null) {
                    AppResult.Success(cached)
                } else {
                    AppResult.Failure(result.error.toAppError())
                }
            }
        }
    }

    override suspend fun getPodcastDetail(id: String): AppResult<PodcastDetail> {
        return when (val result = remoteDataSource.getPodcastDetail(id)) {
            is RemoteResult.Success -> {
                val detail = result.data.toDomain()
                runCatching { localDataSource.cachePodcastDetail(detail) }
                    .onFailure { error ->
                        Log.w(LogTag, "Failed to cache podcast detail id=${detail.id}", error)
                    }
                AppResult.Success(detail)
            }

            is RemoteResult.Failure -> {
                val cached = localDataSource.getPodcastDetail(id)
                if (cached != null) {
                    AppResult.Success(cached)
                } else {
                    AppResult.Failure(result.error.toAppError())
                }
            }
        }
    }
}

private const val LogTag = "PodcastRepository"

private fun NetworkError.toAppError(): AppError {
    return when (this) {
        NetworkError.NoNetwork -> AppError.NoNetwork
        NetworkError.Timeout -> AppError.Timeout
        is NetworkError.Http -> when (statusCode) {
            404 -> AppError.NotFound
            in 500..599 -> AppError.Server
            else -> AppError.Unknown
        }

        NetworkError.CacheMiss -> AppError.CacheMiss
        is NetworkError.Parsing -> AppError.Parsing
        is NetworkError.Unknown -> AppError.Unknown
    }
}

private fun PodcastListResponse.toDomain(): PodcastPage {
    val domainItems = items.map { it.toDomain() }
    val paginationDomain = Pagination(
        page = pagination.page,
        pageSize = pagination.pageSize,
        total = pagination.total,
        totalPages = pagination.totalPages
    )
    val categoryDomain = categories.map { PodcastCategory.from(it.id, it.label) }
    return PodcastPage(items = domainItems, categories = categoryDomain, pagination = paginationDomain)
}

private fun PodcastSummaryDto.toDomain(): Podcast {
    return Podcast(
        id = id,
        title = title,
        category = PodcastCategory.from(category, categoryLabel),
        publishedAt = publishedAt,
        summary = summary,
        audioCount = audioCount,
        hasAudio = hasAudio,
        primaryAudio = primaryAudio?.toDomain(id),
        sourceUrl = sourceUrl,
        imageUrl = imageUrl
    )
}

private fun PodcastDetailDto.toDomain(): PodcastDetail {
    return PodcastDetail(
        id = id,
        title = title,
        category = PodcastCategory.from(category, categoryLabel),
        publishedAt = publishedAt,
        summary = summary,
        content = content,
        audio = audio.map { it.toDomain(id) },
        sourceUrl = sourceUrl,
        imageUrl = imageUrl
    )
}

private fun AudioDto.toDomain(podcastId: String): AudioTrack {
    return AudioTrack(url = url, mimeType = mimeType, title = title, podcastId = podcastId)
}

package com.tunanh.podcast.data.local.asset

import android.content.Context
import com.tunanh.podcast.core.IoDispatcher
import com.tunanh.podcast.data.remote.http.NetworkError
import com.tunanh.podcast.data.remote.podcast.ApiFields
import com.tunanh.podcast.data.remote.podcast.AudioDto
import com.tunanh.podcast.data.remote.podcast.CategoryMetaDto
import com.tunanh.podcast.data.remote.podcast.PaginationDto
import com.tunanh.podcast.data.remote.podcast.PodcastDataSource
import com.tunanh.podcast.data.remote.podcast.PodcastDetailDto
import com.tunanh.podcast.data.remote.podcast.PodcastListResponse
import com.tunanh.podcast.data.remote.podcast.PodcastSummaryDto
import com.tunanh.podcast.data.remote.podcast.RemoteResult
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class PodcastAssetDataSource(
    context: Context,
    private val ioDispatcher: IoDispatcher,
    private val assetFileName: String = DEFAULT_ASSET_FILE
) : PodcastDataSource {

    private val appContext = context.applicationContext
    private val cacheMutex = Mutex()
    private var cachedData: AssetPodcastData? = null

    override suspend fun getPodcasts(
        page: Int,
        pageSize: Int,
        categoryId: String?
    ): RemoteResult<PodcastListResponse> {
        return withContext(ioDispatcher.io) {
            runCatching {
                val data = loadData()
                val filtered = if (categoryId.isNullOrBlank()) {
                    data.summaries
                } else {
                    data.summaries.filter { it.category == categoryId }
                }
                val safePageSize = pageSize.coerceAtLeast(1)
                val safePage = page.coerceAtLeast(1)
                val total = filtered.size
                val totalPages = if (total == 0) 1 else (total + safePageSize - 1) / safePageSize
                val fromIndex = (safePage - 1) * safePageSize
                val toIndex = minOf(fromIndex + safePageSize, total)
                val pageItems = if (fromIndex >= total) emptyList() else filtered.subList(fromIndex, toIndex)

                RemoteResult.Success(
                    PodcastListResponse(
                        items = pageItems,
                        categories = data.categories,
                        pagination = PaginationDto(
                            page = safePage,
                            pageSize = safePageSize,
                            total = total,
                            totalPages = totalPages
                        )
                    )
                )
            }.getOrElse { error ->
                RemoteResult.Failure(error.toNetworkError())
            }
        }
    }

    override suspend fun getPodcastDetail(id: String): RemoteResult<PodcastDetailDto> {
        return withContext(ioDispatcher.io) {
            runCatching {
                val data = loadData()
                val detail = data.detailsById[id]
                    ?: return@runCatching RemoteResult.Failure(NetworkError.Http(404, "Not found"))
                RemoteResult.Success(detail)
            }.getOrElse { error ->
                RemoteResult.Failure(error.toNetworkError())
            }
        }
    }

    private suspend fun loadData(): AssetPodcastData {
        cachedData?.let { return it }
        return cacheMutex.withLock {
            cachedData?.let { return it }
            val raw = appContext.assets.open(assetFileName).bufferedReader().use { it.readText() }
            val root = JSONObject(raw)
            val itemsArray = root.getJSONArray(ROOT_ITEMS)
            val summaries = ArrayList<PodcastSummaryDto>(itemsArray.length())
            val detailsById = LinkedHashMap<String, PodcastDetailDto>(itemsArray.length())
            val categoryMap = LinkedHashMap<String, String>()

            for (index in 0 until itemsArray.length()) {
                val item = itemsArray.getJSONObject(index)
                val detail = parseDetail(item)
                val summary = parseSummary(detail)
                summaries.add(summary)
                detailsById[detail.id] = detail
                if (detail.category.isNotBlank()) {
                    categoryMap.putIfAbsent(detail.category, detail.categoryLabel)
                }
            }

            val categories = categoryMap.map { (id, label) ->
                CategoryMetaDto(id = id, label = label)
            }
            AssetPodcastData(
                summaries = summaries,
                detailsById = detailsById,
                categories = categories
            ).also { cachedData = it }
        }
    }

    private fun parseSummary(detail: PodcastDetailDto): PodcastSummaryDto {
        val audioCount = detail.audio.size
        return PodcastSummaryDto(
            id = detail.id,
            title = detail.title,
            category = detail.category,
            categoryLabel = detail.categoryLabel,
            publishedAt = detail.publishedAt,
            summary = detail.summary,
            audioCount = audioCount,
            hasAudio = audioCount > 0,
            primaryAudio = detail.audio.firstOrNull(),
            sourceUrl = detail.sourceUrl,
            imageUrl = detail.imageUrl
        )
    }

    private fun parseDetail(item: JSONObject): PodcastDetailDto {
        val category = item.getString(ApiFields.FIELD_CATEGORY)
        val summary = item.optString(ApiFields.FIELD_SUMMARY).ifBlank {
            item.optString(FIELD_FALLBACK_TEXT, "")
        }
        return PodcastDetailDto(
            id = item.getString(ApiFields.FIELD_ID),
            title = item.getString(ApiFields.FIELD_TITLE),
            category = category,
            categoryLabel = item.optString(ApiFields.FIELD_CATEGORY_LABEL, category),
            publishedAt = item.getString(ApiFields.FIELD_PUBLISHED_AT),
            summary = summary,
            content = item.optString(ApiFields.FIELD_CONTENT),
            audio = parseAudioList(item.optJSONArray(ApiFields.FIELD_AUDIO)),
            sourceUrl = item.optString(ApiFields.FIELD_SOURCE_URL),
            imageUrl = item.optString(ApiFields.FIELD_IMAGE_URL).takeIf { it.isNotBlank() }
        )
    }

    private fun parseAudioList(audioArray: JSONArray?): List<AudioDto> {
        if (audioArray == null) return emptyList()
        val tracks = ArrayList<AudioDto>(audioArray.length())
        for (index in 0 until audioArray.length()) {
            val audio = audioArray.optJSONObject(index) ?: continue
            tracks.add(parseAudio(audio))
        }
        return tracks
    }

    private fun parseAudio(audio: JSONObject): AudioDto {
        return AudioDto(
            url = audio.getString(ApiFields.FIELD_AUDIO_URL),
            mimeType = audio.getString(ApiFields.FIELD_AUDIO_MIME),
            title = audio.optString(ApiFields.FIELD_AUDIO_TITLE).takeIf { it.isNotBlank() }
        )
    }

    private fun Throwable.toNetworkError(): NetworkError {
        return when (this) {
            is JSONException -> NetworkError.Parsing(message)
            else -> NetworkError.Unknown(this)
        }
    }

    private data class AssetPodcastData(
        val summaries: List<PodcastSummaryDto>,
        val detailsById: Map<String, PodcastDetailDto>,
        val categories: List<CategoryMetaDto>
    )

    companion object {
        private const val DEFAULT_ASSET_FILE = "podcasts.json"
        private const val ROOT_ITEMS = "items"
        private const val FIELD_FALLBACK_TEXT = "fallbackText"
    }
}

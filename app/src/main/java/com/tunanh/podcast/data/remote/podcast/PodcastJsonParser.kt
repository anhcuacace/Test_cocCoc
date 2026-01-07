package com.tunanh.podcast.data.remote.podcast

import org.json.JSONArray
import org.json.JSONObject

class PodcastJsonParser {
    fun parseList(json: String): PodcastListResponse {
        val root = JSONObject(json)
        val items = parseSummaries(root.getJSONArray(ApiFields.ROOT_DATA))
        val categories = parseCategories(root)
        val pagination = parsePagination(root.getJSONObject(ApiFields.ROOT_PAGINATION))
        return PodcastListResponse(items = items, categories = categories, pagination = pagination)
    }

    fun parseDetail(json: String): PodcastDetailDto {
        val obj = JSONObject(json)
        val tracks = parseAudioList(obj.optJSONArray(ApiFields.FIELD_AUDIO))
        return PodcastDetailDto(
            id = obj.getString(ApiFields.FIELD_ID),
            title = obj.getString(ApiFields.FIELD_TITLE),
            category = obj.getString(ApiFields.FIELD_CATEGORY),
            categoryLabel = obj.optString(ApiFields.FIELD_CATEGORY_LABEL, obj.getString(ApiFields.FIELD_CATEGORY)),
            publishedAt = obj.getString(ApiFields.FIELD_PUBLISHED_AT),
            summary = obj.getString(ApiFields.FIELD_SUMMARY),
            content = obj.getString(ApiFields.FIELD_CONTENT),
            audio = tracks,
            sourceUrl = obj.getString(ApiFields.FIELD_SOURCE_URL),
            imageUrl = obj.optString(ApiFields.FIELD_IMAGE_URL).takeIf { it.isNotBlank() }
        )
    }

    private fun parseSummaries(dataArray: JSONArray): List<PodcastSummaryDto> {
        val items = ArrayList<PodcastSummaryDto>(dataArray.length())
        for (i in 0 until dataArray.length()) {
            items.add(parseSummary(dataArray.getJSONObject(i)))
        }
        return items
    }

    private fun parseSummary(obj: JSONObject): PodcastSummaryDto {
        val primaryAudio = obj.optJSONObject(ApiFields.FIELD_PRIMARY_AUDIO)?.let { parseAudio(it) }
        return PodcastSummaryDto(
            id = obj.getString(ApiFields.FIELD_ID),
            title = obj.getString(ApiFields.FIELD_TITLE),
            category = obj.getString(ApiFields.FIELD_CATEGORY),
            categoryLabel = obj.optString(ApiFields.FIELD_CATEGORY_LABEL, obj.getString(ApiFields.FIELD_CATEGORY)),
            publishedAt = obj.getString(ApiFields.FIELD_PUBLISHED_AT),
            summary = obj.getString(ApiFields.FIELD_SUMMARY),
            audioCount = obj.optInt(ApiFields.FIELD_AUDIO_COUNT, 0),
            hasAudio = obj.optBoolean(ApiFields.FIELD_HAS_AUDIO, false),
            primaryAudio = primaryAudio,
            sourceUrl = obj.getString(ApiFields.FIELD_SOURCE_URL),
            imageUrl = obj.optString(ApiFields.FIELD_IMAGE_URL).takeIf { it.isNotBlank() }
        )
    }

    private fun parseCategories(root: JSONObject): List<CategoryMetaDto> {
        return when {
            root.has(ApiFields.ROOT_CATEGORY_META) -> root.getJSONArray(ApiFields.ROOT_CATEGORY_META).toCategoryMetaList()
            root.has(ApiFields.ROOT_CATEGORIES) -> root.getJSONArray(ApiFields.ROOT_CATEGORIES).toList().map {
                CategoryMetaDto(id = it, label = it)
            }
            else -> emptyList()
        }
    }

    private fun parsePagination(paginationObj: JSONObject): PaginationDto {
        return PaginationDto(
            page = paginationObj.getInt(ApiFields.FIELD_PAGE),
            pageSize = paginationObj.getInt(ApiFields.FIELD_PAGE_SIZE),
            total = paginationObj.getInt(ApiFields.FIELD_TOTAL),
            totalPages = paginationObj.getInt(ApiFields.FIELD_TOTAL_PAGES)
        )
    }

    private fun parseAudioList(audioArray: JSONArray?): List<AudioDto> {
        if (audioArray == null) return emptyList()
        val tracks = ArrayList<AudioDto>(audioArray.length())
        for (i in 0 until audioArray.length()) {
            tracks.add(parseAudio(audioArray.getJSONObject(i)))
        }
        return tracks
    }

    private fun parseAudio(jsonObject: JSONObject): AudioDto {
        return AudioDto(
            url = jsonObject.getString(ApiFields.FIELD_AUDIO_URL),
            mimeType = jsonObject.getString(ApiFields.FIELD_AUDIO_MIME),
            title = jsonObject.optString(ApiFields.FIELD_AUDIO_TITLE).takeIf { it.isNotBlank() }
        )
    }

    private fun JSONArray.toCategoryMetaList(): List<CategoryMetaDto> {
        val result = mutableListOf<CategoryMetaDto>()
        for (i in 0 until length()) {
            val obj = getJSONObject(i)
            result.add(
                CategoryMetaDto(
                    id = obj.getString(ApiFields.FIELD_ID),
                    label = obj.optString(ApiFields.FIELD_LABEL, obj.getString(ApiFields.FIELD_ID))
                )
            )
        }
        return result
    }

    private fun JSONArray.toList(): List<String> {
        val result = mutableListOf<String>()
        for (i in 0 until length()) {
            result.add(getString(i))
        }
        return result
    }
}

package com.tunanh.podcast.data.remote.podcast

import com.tunanh.podcast.data.remote.http.ApiResult
import com.tunanh.podcast.data.remote.http.HttpClient
import java.net.URLEncoder

class PodcastApi(
    private val baseUrl: String,
    private val httpClient: HttpClient
) {
    suspend fun getPodcasts(
        page: Int,
        pageSize: Int,
        categoryId: String?
    ): ApiResult {
        val query = buildString {
            append(ApiConfig.QUERY_PAGE).append("=").append(page)
            append("&").append(ApiConfig.QUERY_PAGE_SIZE).append("=").append(pageSize)
            if (!categoryId.isNullOrBlank()) {
                append("&")
                    .append(ApiConfig.QUERY_CATEGORY)
                    .append("=")
                    .append(URLEncoder.encode(categoryId, ApiConfig.CHARSET_UTF8))
            }
        }
        val url = "$baseUrl${ApiConfig.PATH_PODCASTS}?$query"
        return httpClient.get(url)
    }

    suspend fun getPodcastDetail(
        id: String
    ): ApiResult {
        val url = "$baseUrl${ApiConfig.PATH_PODCASTS}/${URLEncoder.encode(id, ApiConfig.CHARSET_UTF8)}"
        return httpClient.get(url)
    }
}

package com.tunanh.podcast.data.remote.http

internal object HttpConfig {
    const val HTTP_GET = "GET"
    const val HEADER_ACCEPT = "Accept"
    const val HEADER_CACHE_CONTROL = "Cache-Control"
    const val CONTENT_TYPE_JSON = "application/json"
    const val CACHE_CONTROL_ONLY_IF_CACHED = "only-if-cached"

    const val CONNECT_TIMEOUT_MS = 8000
    const val READ_TIMEOUT_MS = 300000

    const val DEFAULT_MAX_STALE_SECONDS = 60 * 60 * 24
    const val HTTP_CACHE_SIZE_MB = 50L // share for API + images; larger to avoid eviction
    const val HTTP_CACHE_DIR = "http-cache"
}

data class ApiResponse(
    val status: Int,
    val body: String
)

sealed class ApiResult {
    data class Success(val response: ApiResponse) : ApiResult()
    data class Failure(val error: NetworkError) : ApiResult()
}

interface HttpClient {
    suspend fun get(url: String): ApiResult
}

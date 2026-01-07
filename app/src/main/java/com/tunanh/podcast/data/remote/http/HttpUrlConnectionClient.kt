package com.tunanh.podcast.data.remote.http

import android.util.Log
import com.tunanh.podcast.core.IoDispatcher
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

class HttpUrlConnectionClient(
    private val ioDispatcher: IoDispatcher
) : HttpClient {

    override suspend fun get(url: String): ApiResult {
        return withContext(ioDispatcher.io) {
            val networkResult = performNetwork(url)
            if (networkResult is ApiResult.Failure && networkResult.error.shouldFallbackToCache()) {
                val cacheResult = readFromCache(url)
                if (cacheResult is ApiResult.Success) return@withContext cacheResult
            }
            networkResult
        }
    }

    private fun performNetwork(url: String): ApiResult {
        return runCatching {
            val connection = open(url)
            try {
                val status = connection.responseCode

                if (status == HttpURLConnection.HTTP_NOT_MODIFIED) {
                    return@runCatching readFromCache(url)
                }

                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
                if (status !in 200..299) {
                    return@runCatching ApiResult.Failure(NetworkError.Http(status, body.ifBlank { null }))
                }
                ApiResult.Success(ApiResponse(status = status, body = body))
            } finally {
                connection.disconnect()
            }
        }.getOrElse { throwable -> ApiResult.Failure(throwable.toNetworkError()) }
    }

    private fun readFromCache(url: String): ApiResult {
        val connection = open(url).apply {
            setRequestProperty(
                HttpConfig.HEADER_CACHE_CONTROL,
                "${HttpConfig.CACHE_CONTROL_ONLY_IF_CACHED},max-stale=${HttpConfig.DEFAULT_MAX_STALE_SECONDS}"
            )
        }
        return try {
            val status = connection.responseCode
            if (status !in 200..299) return ApiResult.Failure(NetworkError.CacheMiss)
            val body = connection.inputStream?.bufferedReader()?.use { it.readText() } ?: ""
            ApiResult.Success(ApiResponse(status = status, body = body))
        } catch (e: Exception) {
            Log.w(LogTag, "Cache read failed for $url", e)
            ApiResult.Failure(NetworkError.CacheMiss)
        } finally {
            connection.disconnect()
        }
    }

    private fun open(url: String): HttpURLConnection {
        return (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = HttpConfig.HTTP_GET
            connectTimeout = HttpConfig.CONNECT_TIMEOUT_MS
            readTimeout = HttpConfig.READ_TIMEOUT_MS
            useCaches = true
            setRequestProperty(HttpConfig.HEADER_ACCEPT, HttpConfig.CONTENT_TYPE_JSON)
        }
    }

    private fun Throwable.toNetworkError(): NetworkError {
        return when (this) {
            is SocketTimeoutException -> NetworkError.Timeout
            is UnknownHostException, is ConnectException -> NetworkError.NoNetwork
            else -> NetworkError.Unknown(this)
        }
    }

    private fun NetworkError.shouldFallbackToCache(): Boolean {
        return this is NetworkError.NoNetwork || this is NetworkError.Timeout
    }
}

private const val LogTag = "HttpUrlConnection"

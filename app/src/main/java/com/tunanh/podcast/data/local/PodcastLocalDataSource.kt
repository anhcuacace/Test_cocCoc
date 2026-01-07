package com.tunanh.podcast.data.local

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.tunanh.podcast.core.IoDispatcher
import com.tunanh.podcast.data.local.db.PodcastDatabaseHelper
import com.tunanh.podcast.data.local.db.PodcastDbContract.AudioTable
import com.tunanh.podcast.data.local.db.PodcastDbContract.CategoryTable
import com.tunanh.podcast.data.local.db.PodcastDbContract.PodcastTable
import com.tunanh.podcast.domain.model.AudioTrack
import com.tunanh.podcast.domain.model.Pagination
import com.tunanh.podcast.domain.model.Podcast
import com.tunanh.podcast.domain.model.PodcastCategory
import com.tunanh.podcast.domain.model.PodcastDetail
import com.tunanh.podcast.domain.model.PodcastPage
import kotlinx.coroutines.withContext
import kotlin.math.max

class PodcastLocalDataSource(
    private val dbHelper: PodcastDatabaseHelper,
    private val ioDispatcher: IoDispatcher
) {

    suspend fun cachePodcastSummaries(items: List<Podcast>, categories: List<PodcastCategory>) {
        val now = System.currentTimeMillis()
        withContext(ioDispatcher.io) {
            val db = dbHelper.writableDatabase
            db.beginTransaction()
            try {
                items.forEach { podcast ->
                    // Preserve cached detail content when list refresh runs after a detail fetch.
                    val existingContent = db.getExistingContent(podcast.id)
                    db.insertWithOnConflict(
                        PodcastTable.NAME,
                        null,
                        podcast.toContentValues(now, existingContent),
                        SQLiteDatabase.CONFLICT_REPLACE
                    )
                }
                categories.forEach { category ->
                    db.insertWithOnConflict(
                        CategoryTable.NAME,
                        null,
                        category.toContentValues(),
                        SQLiteDatabase.CONFLICT_REPLACE
                    )
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }

    suspend fun cachePodcastDetail(detail: PodcastDetail) {
        val now = System.currentTimeMillis()
        withContext(ioDispatcher.io) {
            val db = dbHelper.writableDatabase
            db.beginTransaction()
            try {
                db.insertWithOnConflict(
                    PodcastTable.NAME,
                    null,
                    detail.toContentValues(now),
                    SQLiteDatabase.CONFLICT_REPLACE
                )
                db.delete(
                    AudioTable.NAME,
                    "${AudioTable.COL_PODCAST_ID} = ?",
                    arrayOf(detail.id)
                )
                detail.audio.forEach { track ->
                    db.insertWithOnConflict(
                        AudioTable.NAME,
                        null,
                        track.toContentValues(detail.id),
                        SQLiteDatabase.CONFLICT_REPLACE
                    )
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }

    suspend fun getPodcastPage(page: Int, pageSize: Int, categoryId: String?): PodcastPage? {
        return withContext(ioDispatcher.io) {
            val offset = max(0, (page - 1) * pageSize)
            val db = dbHelper.readableDatabase
            val total = db.countPodcasts(categoryId)
            if (total == 0 || offset >= total) return@withContext null
            val totalPages = ((total + pageSize - 1) / pageSize).coerceAtLeast(1)
            val items = db.queryPodcasts(categoryId, pageSize, offset)
            val categories = db.queryCategories()
            PodcastPage(
                items = items.map { it.toDomain() },
                categories = categories,
                pagination = Pagination(
                    page = page,
                    pageSize = pageSize,
                    total = total,
                    totalPages = totalPages
                )
            )
        }
    }

    suspend fun getPodcastDetail(id: String): PodcastDetail? {
        return withContext(ioDispatcher.io) {
            val db = dbHelper.readableDatabase
            val podcast = db.queryPodcast(id) ?: return@withContext null
            if (podcast.content == null) return@withContext null
            val audio = db.queryAudio(id)
            podcast.toDomainDetail(audio)
        }
    }
}

private fun Podcast.toContentValues(updatedAt: Long, content: String? = null): ContentValues {
    return ContentValues().apply {
        put(PodcastTable.COL_ID, id)
        put(PodcastTable.COL_TITLE, title)
        put(PodcastTable.COL_CATEGORY, category.id)
        put(PodcastTable.COL_CATEGORY_LABEL, category.displayLabel)
        put(PodcastTable.COL_PUBLISHED_AT, publishedAt)
        put(PodcastTable.COL_SUMMARY, summary)
        put(PodcastTable.COL_AUDIO_COUNT, audioCount)
        put(PodcastTable.COL_HAS_AUDIO, if (hasAudio) 1 else 0)
        put(PodcastTable.COL_PRIMARY_AUDIO_URL, primaryAudio?.url)
        put(PodcastTable.COL_PRIMARY_AUDIO_MIME, primaryAudio?.mimeType)
        put(PodcastTable.COL_PRIMARY_AUDIO_TITLE, primaryAudio?.title)
        put(PodcastTable.COL_SOURCE_URL, sourceUrl)
        put(PodcastTable.COL_IMAGE_URL, imageUrl)
        put(PodcastTable.COL_CONTENT, content)
        put(PodcastTable.COL_UPDATED_AT, updatedAt)
    }
}

private fun PodcastDetail.toContentValues(updatedAt: Long): ContentValues {
    val primary = audio.firstOrNull()
    return ContentValues().apply {
        put(PodcastTable.COL_ID, id)
        put(PodcastTable.COL_TITLE, title)
        put(PodcastTable.COL_CATEGORY, category.id)
        put(PodcastTable.COL_CATEGORY_LABEL, category.displayLabel)
        put(PodcastTable.COL_PUBLISHED_AT, publishedAt)
        put(PodcastTable.COL_SUMMARY, summary)
        put(PodcastTable.COL_AUDIO_COUNT, audio.size)
        put(PodcastTable.COL_HAS_AUDIO, if (audio.isNotEmpty()) 1 else 0)
        put(PodcastTable.COL_PRIMARY_AUDIO_URL, primary?.url)
        put(PodcastTable.COL_PRIMARY_AUDIO_MIME, primary?.mimeType)
        put(PodcastTable.COL_PRIMARY_AUDIO_TITLE, primary?.title)
        put(PodcastTable.COL_SOURCE_URL, sourceUrl)
        put(PodcastTable.COL_IMAGE_URL, imageUrl)
        put(PodcastTable.COL_CONTENT, content)
        put(PodcastTable.COL_UPDATED_AT, updatedAt)
    }
}

private fun PodcastCategory.toContentValues(): ContentValues {
    return ContentValues().apply {
        put(CategoryTable.COL_ID, id)
        put(CategoryTable.COL_LABEL, displayLabel)
    }
}

private fun AudioTrack.toContentValues(podcastId: String): ContentValues {
    return ContentValues().apply {
        put(AudioTable.COL_PODCAST_ID, podcastId)
        put(AudioTable.COL_URL, url)
        put(AudioTable.COL_MIME_TYPE, mimeType)
        put(AudioTable.COL_TITLE, title)
    }
}

private data class PodcastRow(
    val id: String,
    val title: String,
    val category: String,
    val categoryLabel: String,
    val publishedAt: String,
    val summary: String,
    val audioCount: Int,
    val hasAudio: Boolean,
    val primaryAudioUrl: String?,
    val primaryAudioMimeType: String?,
    val primaryAudioTitle: String?,
    val sourceUrl: String,
    val imageUrl: String?,
    val content: String?
)

private fun SQLiteDatabase.countPodcasts(categoryId: String?): Int {
    val selection = if (categoryId.isNullOrBlank()) null else "${PodcastTable.COL_CATEGORY} = ?"
    val args = if (categoryId.isNullOrBlank()) null else arrayOf(categoryId)
    rawQuery(
        "SELECT COUNT(*) FROM ${PodcastTable.NAME}" + (selection?.let { " WHERE $it" } ?: ""),
        args
    )
        .use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
}

private fun SQLiteDatabase.queryPodcasts(categoryId: String?, limit: Int, offset: Int): List<PodcastRow> {
    val selection = if (categoryId.isNullOrBlank()) null else "${PodcastTable.COL_CATEGORY} = ?"
    val args = if (categoryId.isNullOrBlank()) null else arrayOf(categoryId)
    val cursor = query(
        PodcastTable.NAME,
        PodcastTable.PROJECTION,
        selection,
        args,
        null,
        null,
        "${PodcastTable.COL_PUBLISHED_AT} DESC",
        "$limit OFFSET $offset"
    )
    return cursor.use { c ->
        buildList {
            while (c.moveToNext()) {
                add(c.toPodcastRow())
            }
        }
    }
}

private fun SQLiteDatabase.queryPodcast(id: String): PodcastRow? {
    val cursor = query(
        PodcastTable.NAME,
        PodcastTable.PROJECTION,
        "${PodcastTable.COL_ID} = ?",
        arrayOf(id),
        null,
        null,
        null
    )
    return cursor.use { c ->
        if (c.moveToFirst()) c.toPodcastRow() else null
    }
}

private fun SQLiteDatabase.queryAudio(podcastId: String): List<AudioTrack> {
    val cursor = query(
        AudioTable.NAME,
        AudioTable.PROJECTION,
        "${AudioTable.COL_PODCAST_ID} = ?",
        arrayOf(podcastId),
        null,
        null,
        null
    )
    return cursor.use { c ->
        buildList {
            while (c.moveToNext()) {
                add(
                    AudioTrack(
                        url = c.getString(c.getColumnIndexOrThrow(AudioTable.COL_URL)),
                        mimeType = c.getString(c.getColumnIndexOrThrow(AudioTable.COL_MIME_TYPE)),
                        title = c.getString(c.getColumnIndexOrThrow(AudioTable.COL_TITLE)),
                        podcastId = c.getString(c.getColumnIndexOrThrow(AudioTable.COL_PODCAST_ID))
                    )
                )
            }
        }
    }
}

private fun SQLiteDatabase.queryCategories(): List<PodcastCategory> {
    val cursor = rawQuery(
        """
        SELECT c.${CategoryTable.COL_ID}, c.${CategoryTable.COL_LABEL}, IFNULL(MAX(p.${PodcastTable.COL_PUBLISHED_AT}), '') AS latest
        FROM ${CategoryTable.NAME} c
        LEFT JOIN ${PodcastTable.NAME} p ON p.${PodcastTable.COL_CATEGORY} = c.${CategoryTable.COL_ID}
        GROUP BY c.${CategoryTable.COL_ID}, c.${CategoryTable.COL_LABEL}
        ORDER BY latest DESC, c.${CategoryTable.COL_LABEL} ASC
        """.trimIndent(),
        null
    )
    return cursor.use { c ->
        buildList {
            val idIdx = c.getColumnIndexOrThrow(CategoryTable.COL_ID)
            val labelIdx = c.getColumnIndexOrThrow(CategoryTable.COL_LABEL)
            while (c.moveToNext()) {
                add(
                    PodcastCategory.from(
                        c.getString(idIdx),
                        c.getString(labelIdx)
                    )
                )
            }
        }
    }
}

private fun SQLiteDatabase.getExistingContent(id: String): String? {
    return rawQuery(
        "SELECT ${PodcastTable.COL_CONTENT} FROM ${PodcastTable.NAME} WHERE ${PodcastTable.COL_ID} = ? LIMIT 1",
        arrayOf(id)
    ).use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }
}

private fun Cursor.toPodcastRow(): PodcastRow {
    return PodcastRow(
        id = getString(getColumnIndexOrThrow(PodcastTable.COL_ID)),
        title = getString(getColumnIndexOrThrow(PodcastTable.COL_TITLE)),
        category = getString(getColumnIndexOrThrow(PodcastTable.COL_CATEGORY)),
        categoryLabel = getString(getColumnIndexOrThrow(PodcastTable.COL_CATEGORY_LABEL)),
        publishedAt = getString(getColumnIndexOrThrow(PodcastTable.COL_PUBLISHED_AT)),
        summary = getString(getColumnIndexOrThrow(PodcastTable.COL_SUMMARY)),
        audioCount = getInt(getColumnIndexOrThrow(PodcastTable.COL_AUDIO_COUNT)),
        hasAudio = getInt(getColumnIndexOrThrow(PodcastTable.COL_HAS_AUDIO)) == 1,
        primaryAudioUrl = getString(getColumnIndexOrThrow(PodcastTable.COL_PRIMARY_AUDIO_URL)),
        primaryAudioMimeType = getString(getColumnIndexOrThrow(PodcastTable.COL_PRIMARY_AUDIO_MIME)),
        primaryAudioTitle = getString(getColumnIndexOrThrow(PodcastTable.COL_PRIMARY_AUDIO_TITLE)),
        sourceUrl = getString(getColumnIndexOrThrow(PodcastTable.COL_SOURCE_URL)),
        imageUrl = getString(getColumnIndexOrThrow(PodcastTable.COL_IMAGE_URL)),
        content = getString(getColumnIndexOrThrow(PodcastTable.COL_CONTENT))
    )
}

private fun PodcastRow.toDomain(): Podcast {
    val primaryAudio = primaryAudioUrl?.let {
        AudioTrack(
            url = it,
            mimeType = primaryAudioMimeType.orEmpty(),
            title = primaryAudioTitle,
            podcastId = id
        )
    }
    return Podcast(
        id = id,
        title = title,
        category = PodcastCategory.from(category, categoryLabel),
        publishedAt = publishedAt,
        summary = summary,
        audioCount = audioCount,
        hasAudio = hasAudio,
        primaryAudio = primaryAudio,
        sourceUrl = sourceUrl,
        imageUrl = imageUrl
    )
}

private fun PodcastRow.toDomainDetail(audioTracks: List<AudioTrack>): PodcastDetail {
    return PodcastDetail(
        id = id,
        title = title,
        category = PodcastCategory.from(category, categoryLabel),
        publishedAt = publishedAt,
        summary = summary,
        content = content.orEmpty(),
        audio = audioTracks,
        sourceUrl = sourceUrl,
        imageUrl = imageUrl
    )
}

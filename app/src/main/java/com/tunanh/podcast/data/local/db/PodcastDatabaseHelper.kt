package com.tunanh.podcast.data.local.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.tunanh.podcast.data.local.db.PodcastDbContract.AudioTable
import com.tunanh.podcast.data.local.db.PodcastDbContract.CategoryTable
import com.tunanh.podcast.data.local.db.PodcastDbContract.PodcastTable

private const val DB_NAME = "podcasts.db"
private const val DB_VERSION = 1
private const val INDEX_PODCAST_CATEGORY = "idx_podcasts_category"

class PodcastDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE ${PodcastTable.NAME} (
                ${PodcastTable.COL_ID} TEXT PRIMARY KEY,
                ${PodcastTable.COL_TITLE} TEXT NOT NULL,
                ${PodcastTable.COL_CATEGORY} TEXT NOT NULL,
                ${PodcastTable.COL_CATEGORY_LABEL} TEXT NOT NULL,
                ${PodcastTable.COL_PUBLISHED_AT} TEXT NOT NULL,
                ${PodcastTable.COL_SUMMARY} TEXT NOT NULL,
                ${PodcastTable.COL_AUDIO_COUNT} INTEGER NOT NULL,
                ${PodcastTable.COL_HAS_AUDIO} INTEGER NOT NULL,
                ${PodcastTable.COL_PRIMARY_AUDIO_URL} TEXT,
                ${PodcastTable.COL_PRIMARY_AUDIO_MIME} TEXT,
                ${PodcastTable.COL_PRIMARY_AUDIO_TITLE} TEXT,
                ${PodcastTable.COL_SOURCE_URL} TEXT NOT NULL,
                ${PodcastTable.COL_IMAGE_URL} TEXT,
                ${PodcastTable.COL_CONTENT} TEXT,
                ${PodcastTable.COL_UPDATED_AT} INTEGER NOT NULL
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE ${AudioTable.NAME} (
                ${AudioTable.COL_PODCAST_ID} TEXT NOT NULL,
                ${AudioTable.COL_URL} TEXT NOT NULL,
                ${AudioTable.COL_MIME_TYPE} TEXT NOT NULL,
                ${AudioTable.COL_TITLE} TEXT,
                PRIMARY KEY (${AudioTable.COL_PODCAST_ID}, ${AudioTable.COL_URL}),
                FOREIGN KEY (${AudioTable.COL_PODCAST_ID}) REFERENCES ${PodcastTable.NAME}(${PodcastTable.COL_ID}) ON DELETE CASCADE
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE ${CategoryTable.NAME} (
                ${CategoryTable.COL_ID} TEXT PRIMARY KEY,
                ${CategoryTable.COL_LABEL} TEXT NOT NULL
            );
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX $INDEX_PODCAST_CATEGORY ON ${PodcastTable.NAME}(${PodcastTable.COL_CATEGORY});")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP INDEX IF EXISTS $INDEX_PODCAST_CATEGORY;")
        db.execSQL("DROP TABLE IF EXISTS ${AudioTable.NAME};")
        db.execSQL("DROP TABLE IF EXISTS ${PodcastTable.NAME};")
        db.execSQL("DROP TABLE IF EXISTS ${CategoryTable.NAME};")
        onCreate(db)
    }
}

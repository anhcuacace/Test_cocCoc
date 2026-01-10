package com.tunanh.podcast.di

import android.content.Context
import com.tunanh.podcast.core.DefaultIoDispatcher
import com.tunanh.podcast.core.IoDispatcher
import com.tunanh.podcast.core.audio.AudioPlayer
import com.tunanh.podcast.core.audio.ServiceAudioPlayer
import com.tunanh.podcast.core.imageloading.DefaultImageLoader
import com.tunanh.podcast.core.imageloading.ImageLoader
import com.tunanh.podcast.data.local.PodcastLocalDataSource
import com.tunanh.podcast.data.local.asset.PodcastAssetDataSource
import com.tunanh.podcast.data.local.db.PodcastDatabaseHelper
import com.tunanh.podcast.data.remote.http.HttpUrlConnectionClient
import com.tunanh.podcast.data.remote.podcast.PodcastApi
import com.tunanh.podcast.data.remote.podcast.PodcastDataSource
import com.tunanh.podcast.data.remote.podcast.PodcastJsonParser
import com.tunanh.podcast.data.remote.podcast.PodcastRemoteDataSource
import com.tunanh.podcast.data.repo.PodcastRepositoryImpl
import com.tunanh.podcast.domain.repo.PodcastRepository

class AppContainer(
    context: Context,
    private val config: AppConfig = BuildConfigAppConfig(),
    private val ioDispatcher: IoDispatcher = DefaultIoDispatcher()
) {
    private val appContext = context.applicationContext
    private val httpClient by lazy { HttpUrlConnectionClient(ioDispatcher) }
    private val databaseHelper by lazy { PodcastDatabaseHelper(appContext) }
    val imageLoader: ImageLoader by lazy { DefaultImageLoader(ioDispatcher) }
    val audioPlayer: AudioPlayer by lazy { ServiceAudioPlayer(appContext) }
    val podcastApi: PodcastApi by lazy { PodcastApi(config.baseUrl, httpClient) }
    val jsonParser: PodcastJsonParser by lazy { PodcastJsonParser() }
    private val localDataSource: PodcastLocalDataSource by lazy {
        PodcastLocalDataSource(databaseHelper, ioDispatcher)
    }
    private val podcastDataSource: PodcastDataSource by lazy {
        if (config.useAssetData) {
            PodcastAssetDataSource(appContext, ioDispatcher)
        } else {
            PodcastRemoteDataSource(podcastApi, jsonParser)
        }
    }
    val podcastRepository: PodcastRepository by lazy { PodcastRepositoryImpl(podcastDataSource, localDataSource) }
}

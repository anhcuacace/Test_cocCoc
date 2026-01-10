package com.tunanh.podcast.di

import com.tunanh.podcast.BuildConfig

interface AppConfig {
    val baseUrl: String
    val useAssetData: Boolean
}

class BuildConfigAppConfig : AppConfig {
    override val baseUrl: String = BuildConfig.BASE_URL
    override val useAssetData: Boolean = BuildConfig.USE_ASSET_DATA
}

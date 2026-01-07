package com.tunanh.podcast.di

import com.tunanh.podcast.BuildConfig

interface AppConfig {
    val baseUrl: String
}

class BuildConfigAppConfig : AppConfig {
    override val baseUrl: String = BuildConfig.BASE_URL
}

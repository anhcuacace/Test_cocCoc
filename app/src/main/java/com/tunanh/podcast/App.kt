package com.tunanh.podcast

import android.app.Application
import com.tunanh.podcast.data.remote.http.HttpCache
import com.tunanh.podcast.di.AppContainer
import com.tunanh.podcast.di.BuildConfigAppConfig

class App : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        HttpCache.install(this)
        container = AppContainer(this, BuildConfigAppConfig())
    }
}

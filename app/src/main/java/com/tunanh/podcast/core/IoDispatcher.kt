package com.tunanh.podcast.core

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

interface IoDispatcher {
    val io: CoroutineDispatcher
}

class DefaultIoDispatcher : IoDispatcher {
    override val io: CoroutineDispatcher = Dispatchers.IO
}

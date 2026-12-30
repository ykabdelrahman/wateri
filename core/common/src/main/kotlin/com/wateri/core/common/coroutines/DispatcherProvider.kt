package com.wateri.core.common.coroutines

import kotlinx.coroutines.CoroutineDispatcher

/** Injectable dispatchers so tests can substitute a `TestDispatcher`. */
interface DispatcherProvider {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
}

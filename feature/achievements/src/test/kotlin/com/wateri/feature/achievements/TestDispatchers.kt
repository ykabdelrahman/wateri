package com.wateri.feature.achievements

import com.wateri.core.common.coroutines.DispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher

/** Every dispatcher is the test's own, so background mapping stays on virtual time. */
class TestDispatchers(dispatcher: CoroutineDispatcher) : DispatcherProvider {
    override val main = dispatcher
    override val io = dispatcher
    override val default = dispatcher
}

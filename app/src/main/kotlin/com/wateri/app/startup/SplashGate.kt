package com.wateri.app.startup

import android.os.SystemClock

/**
 * Keeps the launch splash up until the first screen has something real to draw. Whatever goes wrong, the splash
 * never outlives [MAX_HOLD_MS]: the page's own chrome is shown instead.
 */
class SplashGate(private val now: () -> Long = SystemClock::uptimeMillis) {
    private val deadline = now() + MAX_HOLD_MS
    private var released = false

    val isHolding: Boolean get() = !released && now() < deadline

    fun release() {
        released = true
    }

    companion object {
        const val MAX_HOLD_MS = 4_000L
    }
}

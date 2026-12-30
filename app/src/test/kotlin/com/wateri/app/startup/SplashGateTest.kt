package com.wateri.app.startup

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SplashGateTest {
    private var now = 1_000L
    private val gate = SplashGate { now }

    @Test
    fun `holds the splash until the first screen has content`() {
        assertThat(gate.isHolding).isTrue()
        now += SplashGate.MAX_HOLD_MS - 1
        assertThat(gate.isHolding).isTrue()
        gate.release()
        assertThat(gate.isHolding).isFalse()
    }

    @Test
    fun `lets go by itself when content never arrives`() {
        now += SplashGate.MAX_HOLD_MS
        assertThat(gate.isHolding).isFalse()
    }
}

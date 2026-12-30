package com.wateri.core.model.drink

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class HydrationFactorTest {
    @Test
    fun `capped never goes above one and keeps reduced factors`() {
        assertThat(HydrationFactor(1.5).capped().value).isEqualTo(1.0)
        assertThat(HydrationFactor(1.2).capped().value).isEqualTo(1.0)
        assertThat(HydrationFactor(0.9).capped().value).isEqualTo(0.9)
        assertThat(HydrationFactor(1.0).capped().value).isEqualTo(1.0)
    }

    @Test
    fun `old history above one still loads`() {
        assertThat(HydrationFactor(1.5).value).isEqualTo(1.5)
    }

    @Test
    fun `differs from volume only when the factor is not one`() {
        assertThat(HydrationFactor(1.0).differsFromVolume).isFalse()
        assertThat(HydrationFactor(0.9).differsFromVolume).isTrue()
        assertThat(HydrationFactor(1.2).differsFromVolume).isTrue()
    }

    @Test
    fun `custom drinks pick between half and full volume`() {
        assertThat(HydrationFactor.CUSTOM_RANGE.start).isEqualTo(0.5)
        assertThat(HydrationFactor.CUSTOM_RANGE.endInclusive).isEqualTo(HydrationFactor.MAX)
    }
}

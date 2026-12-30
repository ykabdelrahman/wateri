package com.wateri.feature.history

import com.google.common.truth.Truth.assertThat
import com.wateri.feature.history.chart.AxisLabels
import org.junit.Test

/** S22 D3: Day labels every 6 hours thin out instead of overlapping at large text. */
class AxisLabelsTest {
    // 24 hourly slots with "12 AM", "6 AM", "12 PM", "6 PM" every 6th.
    private fun day(width: Int) = List(24) { if (it % 6 == 0) width else null }

    @Test
    fun `labels that fit are all shown`() {
        assertThat(AxisLabels.stride(day(width = 40), band = 12f, gap = 10f)).isEqualTo(1)
    }

    @Test
    fun `wide labels keep every other one`() {
        val widths = day(width = 100)
        val stride = AxisLabels.stride(widths, band = 12f, gap = 10f)
        assertThat(stride).isEqualTo(2)
        val shown = widths.indices.filter { AxisLabels.shown(widths.map { w -> w != null }, it, stride) }
        assertThat(shown).containsExactly(0, 12).inOrder()
    }

    @Test
    fun `clamping the first label cannot make midnight overlap noon`() {
        val offsets = AxisLabels.positions(day(width = 100), band = 12f, gap = 10f)
        assertThat(offsets.keys).containsExactly(0, 18)
        assertThat(offsets.getValue(0)).isEqualTo(0f)
        assertThat(offsets.getValue(18)).isAtLeast(110f)
    }

    @Test
    fun `plot labels stay inside their bounds across window sizes`() {
        val widths = listOf(32, 41, 27, 55, 38, 31, 50)
        for (width in 30..540 step 5) {
            var right = 0f
            val offset = AxisLabels.positions(widths, width / 7f, 8f)
            for ((index, x) in offset) {
                assertThat(x).isAtLeast(right)
                right = x + widths[index]
                assertThat(right).isAtMost(width + 0.01f)
                right += 8f
            }
        }
    }

    @Test
    fun `a single label never thins`() {
        assertThat(AxisLabels.stride(listOf(null, 300, null), band = 5f, gap = 10f)).isEqualTo(1)
    }
}

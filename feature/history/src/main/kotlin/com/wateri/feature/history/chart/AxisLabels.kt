package com.wateri.feature.history.chart

import kotlin.math.ceil

/**
 * Thins the x-axis labels when they no longer fit their slots (large text, narrow screens): every
 * [stride]-th label is kept, counting only the slots that have one, so "12 AM 6 AM 12 PM 6 PM" becomes
 * "12 AM 12 PM" instead of printing on top of each other.
 */
internal object AxisLabels {
    /** 1 when every label fits; otherwise how many labelled slots each shown label needs. */
    fun stride(widths: List<Int?>, band: Float, gap: Float): Int {
        val labelled = widths.indices.filter { widths[it] != null }
        if (labelled.size < 2 || band <= 0f) return 1
        val step = labelled.zipWithNext { a, b -> b - a }.min() * band
        val widest = labelled.maxOf { widths[it]!! } + gap
        return ceil(widest / step).toInt().coerceAtLeast(1)
    }

    /** Actual offsets relative to the plot. Edge labels shift inward, which can use up the nominal gap. */
    fun positions(widths: List<Int?>, band: Float, gap: Float): Map<Int, Float> {
        if (band <= 0f) return emptyMap()
        val plotWidth = widths.size * band
        val labelled = widths.map { it != null && it > 0 && it <= plotWidth }
        val count = labelled.count { it }
        if (count == 0) return emptyMap()
        val start = stride(widths, band, gap).coerceAtMost(count)
        for (step in start..count) {
            val placed = mutableMapOf<Int, Float>()
            var edge = 0f
            var fits = true
            for ((index, width) in widths.withIndex()) {
                if (width == null || !shown(labelled, index, step)) continue
                val centred = band * (index + 0.5f) - width / 2f
                val x = centred.coerceIn(0f, plotWidth - width)
                if (x < edge) {
                    fits = false
                    break
                }
                placed[index] = x
                edge = x + width + gap
            }
            if (fits) return placed
        }
        return emptyMap()
    }

    /** Whether the label at [index] is drawn: the n-th labelled slot is shown when n is a multiple of [stride]. */
    fun shown(labelled: List<Boolean>, index: Int, stride: Int): Boolean {
        if (!labelled[index]) return false
        val position = (0 until index).count { labelled[it] }
        return position % stride == 0
    }
}

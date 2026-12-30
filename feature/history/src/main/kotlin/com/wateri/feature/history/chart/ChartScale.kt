package com.wateri.feature.history.chart

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/**
 * A y-axis from 0 to [top] with evenly spaced, round [ticks] (in the display unit, e.g. ml or oz).
 * Built by [nice] so the axis reads "0 · 1,000 · 2,000 · 3,000" rather than "0 · 1,485 · 2,970".
 */
data class ChartScale(val top: Double, val ticks: List<Double>) {
    /** 0..1 position of [value] on the axis. */
    fun fraction(value: Double): Float = if (top <= 0.0) 0f else (value / top).coerceIn(0.0, 1.0).toFloat()

    companion object {
        private val STEPS = doubleArrayOf(1.0, 2.0, 2.5, 5.0, 10.0)

        /** Smallest round axis that holds [max] with at most [maxTicks] intervals; [fallback] when there is no data. */
        fun nice(max: Double, maxTicks: Int = 3, fallback: Double = 1.0): ChartScale {
            val target = if (max > 0.0) max else fallback
            val rough = target / maxTicks
            val magnitude = 10.0.pow(floor(log10(rough)))
            val step = STEPS.first { it * magnitude >= rough } * magnitude
            val count = ceil(target / step - 1e-9).toInt().coerceAtLeast(1)
            return ChartScale(step * count, (0..count).map { it * step })
        }
    }
}

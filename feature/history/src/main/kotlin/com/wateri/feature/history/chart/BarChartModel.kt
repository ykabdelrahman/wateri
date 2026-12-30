package com.wateri.feature.history.chart

import androidx.compose.runtime.Immutable

/**
 * Display-ready data for [BarChart], already converted to the user's volume unit. [line] (optional) is a
 * running total aligned to bar indices; it may be shorter than [values] (it stops at "now").
 * [labels] are x-axis labels (null = unlabelled slot); [tooltips] the text shown when a bar is tapped.
 */
@Immutable
data class BarChartModel(
    val values: List<Double>,
    val labels: List<String?>,
    val tooltips: List<String>,
    val scale: ChartScale,
    val tickLabels: List<String>,
    val goal: Double? = null,
    val goalLabel: String? = null,
    val line: List<Double> = emptyList(),
    val future: List<Boolean> = values.map { false },
    /** Index whose x label is emphasised (today / this month). */
    val emphasis: Int? = null,
) {
    init {
        require(labels.size == values.size && tooltips.size == values.size) { "one label/tooltip per bar" }
        require(tickLabels.size == scale.ticks.size) { "one label per tick" }
    }
}

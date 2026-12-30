package com.wateri.feature.widgets.state

import androidx.annotation.ColorInt
import com.wateri.core.model.appearance.CharacterId

/**
 * Everything a Wateri widget draws, already formatted. Colours are ARGB ints so the state stays
 * plain data (and JVM-testable); the Glance layer wraps them in colour providers.
 *
 * @param progress share of the goal, clamped to 0..1 for the visuals; [percent] is not clamped.
 * @param bands colour bands of the water column bottom-up; fractions sum to 1 (empty = no water).
 */
data class WidgetState(
    val total: String,
    val goal: String,
    val remaining: String,
    val percent: Int,
    val progress: Float,
    val goalReached: Boolean,
    val bands: List<WidgetBand>,
    val cups: List<WidgetCup>,
    val character: CharacterId,
    val theme: WidgetTheme,
) {
    /** Ring arcs: each band's share of the *goal* (the full circle = 100 %). */
    val ringSegments: List<WidgetBand> get() = bands.map { it.copy(fraction = it.fraction * progress) }
}

/** One colour band; [fraction] is its share of the water column (or of the goal, for ring arcs). */
data class WidgetBand(@ColorInt val color: Int, val fraction: Float)

/** A one-tap cup button. [volume] is formatted in the user's unit ("250 ml"). */
data class WidgetCup(
    val id: Long,
    val name: String,
    val volume: String,
    val icon: String,
    @ColorInt val color: Int,
    val tallWater: Boolean = false,
)

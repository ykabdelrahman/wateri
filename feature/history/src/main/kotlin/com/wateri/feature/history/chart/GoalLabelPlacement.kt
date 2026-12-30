package com.wateri.feature.history.chart

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size

/**
 * Where the goal line's label goes: at the line's left end, just above it, unless that would sit on a mark
 * (a column, the running-total line or its end dot). Then below the line, then at the right end above and below;
 * if every spot is taken the goal is already printed in the card header.
 */
internal object GoalLabelPlacement {
    fun place(plot: Rect, goalY: Float, label: Size, gap: Float, marks: List<Rect>): Offset? {
        val above = goalY - gap - label.height
        val below = goalY + gap
        val left = plot.left + gap
        val right = plot.right - label.width
        val candidates = listOf(Offset(left, above), Offset(left, below), Offset(right, above), Offset(right, below))
        return candidates.firstOrNull { spot ->
            val box = Rect(spot, label)
            box.left >= plot.left && box.right <= plot.right &&
                box.top >= 0f && box.bottom <= plot.bottom &&
                marks.none { it.overlaps(box) }
        }
    }

    /** Marks of a running-total line through [points]: each vertex and segment midpoint, padded by [radius]. */
    fun lineMarks(points: List<Offset>, radius: Float): List<Rect> =
        (points + points.zipWithNext { a, b -> Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f) })
            .map { Rect(it, radius) }
}

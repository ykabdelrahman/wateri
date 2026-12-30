package com.wateri.feature.history

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.google.common.truth.Truth.assertThat
import com.wateri.feature.history.chart.GoalLabelPlacement
import org.junit.Test

class GoalLabelPlacementTest {
    private val plot = Rect(40f, 30f, 340f, 200f)
    private val label = Size(80f, 16f)
    private val goalY = 60f

    @Test
    fun `label sits above the left end of the goal line when nothing is there`() {
        assertThat(GoalLabelPlacement.place(plot, goalY, label, 2f, emptyList())).isEqualTo(Offset(42f, 42f))
    }

    @Test
    fun `the running total end dot near the goal on the right never collides`() {
        val dot = GoalLabelPlacement.lineMarks(listOf(Offset(320f, 58f)), 6f)
        assertThat(GoalLabelPlacement.place(plot, goalY, label, 2f, dot)).isEqualTo(Offset(42f, 42f))
    }

    @Test
    fun `a column under the left spot pushes the label below, then to the right`() {
        val column = Rect(45f, 40f, 60f, 200f)
        assertThat(GoalLabelPlacement.place(plot, goalY, label, 2f, listOf(column))).isEqualTo(Offset(260f, 42f))
        val shortColumn = Rect(45f, 50f, 60f, 61f)
        assertThat(GoalLabelPlacement.place(plot, goalY, label, 2f, listOf(shortColumn))).isEqualTo(Offset(42f, 62f))
    }

    @Test
    fun `hide the duplicate goal label when it would cover the data`() {
        assertThat(GoalLabelPlacement.place(plot, goalY, label, 2f, listOf(plot))).isNull()
    }

    @Test
    fun `a wide label must not spill into the axis at a large font scale`() {
        val wide = Size(plot.width + 20f, 30f)
        assertThat(GoalLabelPlacement.place(plot, goalY, wide, 2f, emptyList())).isNull()
    }
}

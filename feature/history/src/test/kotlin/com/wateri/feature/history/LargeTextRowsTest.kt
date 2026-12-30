package com.wateri.feature.history

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.history.component.LogRow
import com.wateri.feature.history.component.PeriodStatsRow
import java.time.LocalTime
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** S24: at font scale 2 the log row keeps its time on one line and the stats keep "0 of 1 day" whole. */
@RunWith(AndroidJUnit4::class)
class LargeTextRowsTest {
    @get:Rule
    val compose = createComposeRule()

    private val formats = HistoryFormats(Locale.US, is24Hour = false, unit = VolumeUnit.ML)

    private fun layoutOf(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(text, substring = true, useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
        return results.single()
    }

    private fun show(fontScale: Float, content: @androidx.compose.runtime.Composable () -> Unit) = compose.setContent {
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
            WateriTheme(content = content)
        }
    }

    private val item = LogItem(1, "Water", "water", "#3498db", Milliliters(250.0), LocalTime.of(10, 43), 0.13)

    @Test
    fun `log row time stays on one line and percent is not ellipsized at font scale 2`() {
        show(2f) { LogRow(item, formats, {}, Modifier.width(360.dp)) }
        val time = layoutOf("10:43")
        assertThat(time.lineCount).isEqualTo(1)
        // Robolectric's test font makes hasVisualOverflow meaningless, so the layout is checked structurally: the
        // percent sits in the name's column (stacked) and the beside-the-name "daily goal" caption is gone.
        assertThat(layoutOf("13%").lineCount).isEqualTo(1)
        compose.onNodeWithText("daily goal", substring = true, useUnmergedTree = true).assertDoesNotExist()
        assertThat(layoutOf("Water").layoutInput.maxLines).isEqualTo(3)
    }

    @Test
    fun `stats goal tile is not truncated at font scale 2`() {
        show(2f) {
            PeriodStatsRow(PeriodStats(goalDays = 0, elapsedDays = 1), formats, Modifier.width(360.dp))
        }
        val goal = layoutOf("0 of 1 day")
        assertThat(goal.lineCount).isAtMost(2)
        assertThat(goal.layoutInput.maxLines).isAtLeast(2)
    }
}

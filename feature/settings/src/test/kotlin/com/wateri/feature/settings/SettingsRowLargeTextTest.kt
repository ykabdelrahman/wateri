package com.wateri.feature.settings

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
import com.google.common.truth.Truth.assertWithMessage
import com.wateri.core.designsystem.R as DsR
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.ToggleRow
import com.wateri.core.designsystem.theme.WateriTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** S22 D4: at font scale 2 a row's value no longer squeezes its title into "Notific / ation". */
@RunWith(AndroidJUnit4::class)
class SettingsRowLargeTextTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(fontScale: Float) = compose.setContent {
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
            WateriTheme {
                SettingsRow(
                    TITLE,
                    Modifier.width(320.dp),
                    value = "Allowed",
                    leadingIcon = DsR.drawable.ui_clock,
                    onClick = {},
                )
            }
        }
    }

    private fun titleLayout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        val node = compose.onNodeWithText(TITLE).fetchSemanticsNode()
        node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
        return results.single()
    }

    @Test
    fun `title breaks only between words at font scale 2`() {
        show(fontScale = 2f)
        val layout = titleLayout()
        for (line in 0 until layout.lineCount - 1) {
            val end = layout.getLineEnd(line)
            val atSpace = TITLE[end - 1] == ' ' || TITLE.getOrNull(end) == ' '
            assertWithMessage("line $line ends at $end").that(atSpace).isTrue()
        }
        compose.onNodeWithText("Allowed").assertExists()
    }

    @Test
    fun `a switch row title is not split at font scale 2`() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                WateriTheme {
                    ToggleRow("Achievements", true, {}, Modifier.width(280.dp), leadingIcon = DsR.drawable.ui_clock)
                }
            }
        }
        val results = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText("Achievements").fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
        assertThat(results.single().lineCount).isEqualTo(1)
    }

    @Test
    fun `value stays beside the title at normal size`() {
        show(fontScale = 1f)
        assertThat(titleLayout().lineCount).isEqualTo(1)
    }

    private companion object {
        const val TITLE = "Notification permission"
    }
}

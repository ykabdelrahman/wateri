package com.wateri.core.designsystem

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.theme.WateriTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** S24: "Battery settings" wraps to two lines at font scale 2 instead of ending in "…". */
@RunWith(AndroidJUnit4::class)
class SecondaryButtonLargeTextTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(fontScale: Float) = compose.setContent {
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
            WateriTheme { SecondaryButton("Battery settings", onClick = {}, modifier = Modifier.width(120.dp)) }
        }
    }

    private fun layout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText("Battery settings").fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
        return results.single()
    }

    // Robolectric's test font measures a glyph at about 1 px, so a real wrap can't be observed here; the layout
    // input proves the label may use two centred lines, and the phone run (research/screens/phone/s24) the look.
    @Test
    fun `label may wrap to two centred lines at font scale 2`() {
        show(2f)
        val input = layout().layoutInput
        assertThat(input.maxLines).isEqualTo(2)
        assertThat(input.softWrap).isTrue()
        assertThat(input.style.textAlign).isEqualTo(TextAlign.Center)
    }

    @Test
    fun `label stays on one line at normal size`() {
        show(1f)
        assertThat(layout().lineCount).isEqualTo(1)
    }
}

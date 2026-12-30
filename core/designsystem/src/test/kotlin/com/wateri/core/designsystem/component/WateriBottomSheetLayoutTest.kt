package com.wateri.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertWithMessage
import com.wateri.core.designsystem.theme.WateriTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * S27 (W1): the sheet body scrolls, so its content is measured at its natural height. Before, a plain Column
 * handed a FlowRow only the height that was left; a few px less dropped a whole 48 dp chip line, which on the
 * custom-message sheet flickered as the sheet moved.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class WateriBottomSheetLayoutTest {
    @get:Rule
    val compose = createComposeRule()

    private val noDrag = object : NestedScrollConnection {}

    /** Five 48 dp chips, two per line: three lines, 48 * 3 + 8 * 2 + 16 bottom padding = 176 dp of content. */
    @OptIn(ExperimentalLayoutApi::class)
    private fun showChips(height: Dp) = compose.setContent {
        WateriTheme {
            Box(Modifier.width(320.dp).height(height)) {
                SheetBody(noDrag) {
                    FlowRow(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        repeat(CHIPS) { Box(Modifier.size(150.dp, 48.dp).testTag("chip$it")) }
                    }
                }
            }
        }
    }

    private fun placedChips() = (0 until CHIPS).count {
        compose.onNodeWithTag("chip$it").fetchSemanticsNode().layoutInfo.isPlaced
    }

    private fun assertAllChipsReachable(height: Dp) {
        showChips(height)
        assertWithMessage("placed chips at $height").that(placedChips()).isEqualTo(CHIPS)
        compose.onNodeWithTag("chip${CHIPS - 1}").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `all chip lines are placed when the viewport fits the content exactly`() = assertAllChipsReachable(176.dp)

    // xhdpi: 0.5 dp is 1 px, the "few px short" case that used to drop the last line.
    @Test
    fun `all chip lines are placed when the viewport is one px short`() = assertAllChipsReachable(175.5.dp)

    @Test
    fun `all chip lines are placed and the last is reachable in a short viewport`() = assertAllChipsReachable(120.dp)

    @Test
    @Config(qualifiers = "w360dp-h470dp-xhdpi")
    fun `number pad sheet scrolls to its last key at font scale 2 in a short window`() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                WateriTheme {
                    WateriBottomSheet(onDismissRequest = {}) {
                        SheetHeader("Drink amount", onClose = {}, onConfirm = {})
                        Box(Modifier.height(120.dp))
                        NumberPad(onKey = {}, Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Delete last digit").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Close").performScrollTo().assertIsDisplayed()
    }

    private companion object {
        const val CHIPS = 5
    }
}

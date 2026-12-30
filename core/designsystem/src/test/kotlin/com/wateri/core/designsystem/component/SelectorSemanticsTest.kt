package com.wateri.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.designsystem.theme.WateriTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * W2: the selectors lost their ripple (wateriSelectable / wateriToggleable), but each one must still be a
 * single node with its role, its selected / toggle state and a click action, and still switch on a tap.
 */
@RunWith(AndroidJUnit4::class)
class SelectorSemanticsTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(content: @Composable () -> Unit) = compose.setContent { WateriTheme { content() } }

    private fun hasRole(role: Role) = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

    private val noSelectedState = SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected)

    @Test
    fun `segmented tabs are selectable tabs in a group and switch on tap`() {
        show {
            var index by remember { mutableIntStateOf(0) }
            SegmentedTabs(listOf("Day", "Week", "Month"), index, { index = it }, Modifier.width(320.dp))
        }
        compose.onNodeWithText("Day").assert(hasRole(Role.Tab)).assertIsSelected().assertHasClickAction()
        compose.onNodeWithText("Month").assert(hasRole(Role.Tab)).assertIsNotSelected().performClick()
        compose.onNodeWithText("Month").assertIsSelected()
        compose.onNodeWithText("Day").assertIsNotSelected()
        val group = SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)
        compose.onNode(group).assertExists()
    }

    @Test
    fun `choice chips are radio buttons with a selected state`() {
        show {
            var water by remember { mutableStateOf(true) }
            Column {
                ChoiceChip("Water", selected = water, onClick = { water = true })
                ChoiceChip("Coffee", selected = !water, onClick = { water = false })
            }
        }
        compose.onNodeWithText("Water").assert(hasRole(Role.RadioButton)).assertIsSelected().assertHasClickAction()
        compose.onNodeWithText("Coffee").assert(hasRole(Role.RadioButton)).assertIsNotSelected().performClick()
        compose.onNodeWithText("Coffee").assertIsSelected()
    }

    @Test
    fun `action chip is a button without a selected state`() {
        var taps = 0
        show { ActionChip("#goal", onClick = { taps++ }) }
        compose.onNodeWithText("#goal").assert(hasRole(Role.Button)).assert(noSelectedState)
            .assertHasClickAction().performClick()
        assertThat(taps).isEqualTo(1)
    }

    @Test
    fun `colour swatches are radio buttons with a label and selected state`() {
        val red = Color.Red
        val blue = Color.Blue
        show {
            var picked by remember { mutableStateOf(red) }
            ColorGrid(listOf(red, blue), picked, { picked = it }, Modifier.width(320.dp))
        }
        compose.onNodeWithContentDescription("Colour 1").assert(hasRole(Role.RadioButton)).assertIsSelected()
        compose.onNodeWithContentDescription("Colour 2").assertIsNotSelected().assertHasClickAction().performClick()
        compose.onNodeWithContentDescription("Colour 2").assertIsSelected()
    }

    @Test
    fun `a saved colour outside the palette remains selected and standard swatches have names`() {
        show {
            var picked by remember { mutableStateOf(Color(0xFF4FA84B)) }
            ColorGrid(DrinkPalette.colors, picked, { picked = it }, Modifier.width(320.dp))
        }
        compose.onNodeWithContentDescription("Current colour").assertIsSelected()
        compose.onNodeWithContentDescription("Lake blue").assertIsNotSelected().performClick()
        compose.onNodeWithContentDescription("Lake blue").assertIsSelected()
        compose.onNodeWithContentDescription("Current colour").assertDoesNotExist()
    }

    @Test
    fun `icon grid circles are radio buttons`() {
        show { IconGrid(listOf("glass", "mug"), "mug", {}, Modifier.width(320.dp)) }
        compose.onNodeWithContentDescription("mug").assert(hasRole(Role.RadioButton)).assertIsSelected()
        compose.onNodeWithContentDescription("glass").assertIsNotSelected().assertHasClickAction()
    }

    @Test
    fun `toggle row is one switch node that toggles on tap`() {
        show {
            var on by remember { mutableStateOf(false) }
            ToggleRow("Haptics", on, { on = it })
        }
        compose.onNodeWithText("Haptics").assert(hasRole(Role.Switch)).assertIsOff().assertHasClickAction()
            .performClick()
        compose.onNodeWithText("Haptics").assertIsOn()
    }

    @Test
    fun `toggle row accessory stays its own button`() {
        var deleted = false
        show {
            ToggleRow("08:00", checked = true, onCheckedChange = {}, accessory = {
                Box(Modifier.size(48.dp).wateriClickable { deleted = true }) { Text("Delete") }
            })
        }
        compose.onNodeWithText("Delete").assert(hasRole(Role.Button)).performClick()
        assertThat(deleted).isTrue()
        compose.onNodeWithText("08:00")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.On))
    }

    @Test
    fun `option card is a selectable radio button`() {
        show { SelectableOptionCard("Male", selected = true, onClick = {}) }
        compose.onNode(hasText("Male") and isSelectable()).assert(hasRole(Role.RadioButton)).assertIsSelected()
            .assertHasClickAction()
    }
}

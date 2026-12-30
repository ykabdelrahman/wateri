package com.wateri.feature.log

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.drink.DrinkCatalog
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The Other Drinks sheet under TalkBack: labelled icon buttons, a spoken amount, radio-style drink chips. */
@RunWith(AndroidJUnit4::class)
class LogSemanticsTest {
    @get:Rule
    val compose = createComposeRule()

    private val state = LogUiState(
        loading = false,
        drinks = DrinkCatalog.defaultActive,
        selected = DrinkCatalog.byId(DrinkCatalog.WATER_ID),
        digits = "250",
        date = LocalDate.of(2026, 10, 20),
        time = LocalTime.of(18, 45),
        today = LocalDate.of(2026, 10, 20),
    )

    @Test
    fun `header has a heading and labelled icon buttons`() {
        compose.setContent { WateriTheme { LogContent(state, LogActions()) } }
        compose.onNode(hasText("Log a drink") and isHeading()).assertExists()
        compose.onNodeWithContentDescription("Search drinks").assertHasClickAction()
        compose.onNodeWithContentDescription("Close").assertHasClickAction()
    }

    @Test
    @Config(qualifiers = "w840dp-h390dp-land")
    fun `wide screens keep the amount and number pad side by side`() {
        compose.setContent { WateriTheme { LogContent(state, LogActions()) } }
        val amount = compose.onNodeWithContentDescription("Amount 250 ml of Water")
            .assertIsDisplayed().getBoundsInRoot()
        val key = compose.onNodeWithContentDescription("7").assertIsDisplayed().getBoundsInRoot()
        assertThat(amount.right.value).isAtMost(key.left.value)
        compose.onNodeWithText("Add drink").assertIsDisplayed().assertHasClickAction()
    }

    @Test
    @Config(qualifiers = "w1200dp-h800dp-land")
    fun `tablet opens on the edited drink with the keypad and time beside the catalogue`() {
        val last = state.drinks.last()
        val edit = state.copy(mode = LogMode.EDIT, selected = last)
        compose.setContent { WateriTheme { LogContent(edit, LogActions()) } }
        val choice = compose.onNode(isSelectable() and hasText(last.name)).assertIsSelected().assertIsDisplayed()
            .getBoundsInRoot()
        val key = compose.onNodeWithContentDescription("7").assertIsDisplayed().getBoundsInRoot()
        val date = compose.onNodeWithText("Today").assertIsDisplayed().getBoundsInRoot()
        assertThat(choice.right.value).isAtMost(key.left.value)
        assertThat(date.bottom.value).isAtMost(key.top.value)
        assertThat((key.bottom - key.top).value).isGreaterThan(52f)
        compose.onNodeWithText("Delete").assertIsDisplayed().assertHasClickAction()
        compose.onNodeWithText("Save changes").assertIsDisplayed().assertHasClickAction()
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w600dp-h320dp-land-xhdpi")
    fun `large text in landscape keeps save legible and delete opens confirmation`() =
        checkCompactActions("Edit drink", "Save changes", "Delete this drink?")

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "ar-w600dp-h320dp-land-xhdpi")
    fun `large Arabic text keeps save legible and delete opens confirmation`() =
        checkCompactActions("تعديل المشروب", "حفظ التغييرات", "حذف المشروب؟")

    private fun layoutOf(text: String): TextLayoutResult {
        val label = compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        label.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
        return layouts.single()
    }

    private fun checkCompactActions(title: String, saveLabel: String, deleteLabel: String) {
        var deleted = false
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                WateriTheme {
                    LogContent(state.copy(mode = LogMode.EDIT), LogActions(onDelete = { deleted = true }))
                }
            }
        }
        compose.onNodeWithText(saveLabel).assertIsDisplayed().assertHasClickAction()
        assertThat(layoutOf(title).hasVisualOverflow).isFalse()
        assertThat(layoutOf(saveLabel).hasVisualOverflow).isFalse()
        val delete = compose.onNodeWithContentDescription(deleteLabel).assertIsDisplayed()
        val bounds = delete.getBoundsInRoot()
        assertThat(bounds.right - bounds.left).isAtLeast(48.dp)
        assertThat(bounds.bottom - bounds.top).isAtLeast(48.dp)
        delete.performClick()
        compose.onNodeWithText(deleteLabel).assertIsDisplayed()
        assertThat(deleted).isFalse()
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w320dp-h604dp-port-xhdpi")
    fun `confirmation keeps each action label on one line at double font size`() {
        var dismissed = false
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                WateriTheme {
                    Box(Modifier.width(280.dp)) {
                        DeleteActions(onDelete = { error("Unexpected deletion") }, onDismiss = { dismissed = true })
                    }
                }
            }
        }
        for (label in listOf("Cancel", "Delete")) {
            compose.onNodeWithText(label).assertIsDisplayed()
            val layout = layoutOf(label)
            assertThat(layout.lineCount).isEqualTo(1)
            assertThat(layout.isLineEllipsized(0)).isFalse()
            assertThat(layout.getLineEnd(0, visibleEnd = true)).isEqualTo(label.length)
        }
        compose.onNodeWithText("Cancel").performClick()
        assertThat(dismissed).isTrue()
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w600dp-h220dp-land-xhdpi")
    fun `the heading shows the live amount when a long drink label pushes it below the viewport`() {
        val coffee = state.copy(selected = DrinkCatalog.byId(DrinkCatalog.COFFEE_ID))
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                WateriTheme { LogContent(coffee, LogActions()) }
            }
        }
        compose.onNode(hasText("250 ml") and isHeading()).assertIsDisplayed()
        compose.onNodeWithContentDescription("1").assertIsDisplayed()
    }

    @Test
    fun `amount is one polite live region`() {
        compose.setContent { WateriTheme { LogContent(state, LogActions()) } }
        compose.onNodeWithContentDescription("Amount 250 ml of Water")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))
    }

    @Test
    fun `coffee shows and speaks what the amount counts as`() {
        val coffee = state.copy(selected = DrinkCatalog.byId(DrinkCatalog.COFFEE_ID))
        compose.setContent { WateriTheme { LogContent(coffee, LogActions()) } }
        compose.onNodeWithContentDescription("Amount 250 ml of Coffee. Counts as 225 ml").assertExists()
    }

    @Test
    fun `water says nothing about counting differently`() {
        compose.setContent { WateriTheme { LogContent(state, LogActions()) } }
        compose.onNodeWithContentDescription("Amount 250 ml of Water").assertExists()
        compose.onNodeWithContentDescription("Counts as", substring = true).assertDoesNotExist()
    }

    @Test
    fun `drink chips are selectable and number pad keys are labelled`() {
        compose.setContent { WateriTheme { LogContent(state, LogActions()) } }
        compose.onNode(hasText("Water") and isSelectable()).assertIsSelected()
        compose.onNodeWithContentDescription("Delete last digit").assertHasClickAction()
        compose.onNodeWithContentDescription("7").assertHasClickAction()
        compose.onNodeWithText("Add drink").assertHasClickAction()
    }
}

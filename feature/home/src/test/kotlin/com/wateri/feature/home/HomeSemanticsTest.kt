package com.wateri.feature.home

import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.unit.Milliliters
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** What TalkBack gets on Home: one progress stop with its range, and cups that say what a tap logs. */
@RunWith(AndroidJUnit4::class)
class HomeSemanticsTest {
    @get:Rule
    val compose = createComposeRule()

    private val state = HomeUiState(
        loading = false,
        total = Milliliters(920.0),
        goal = Milliliters(2_700.0),
        remaining = Milliliters(1_780.0),
        progress = 0.34f,
        percent = 34,
        cups = DefaultCups.all,
    )

    private fun show(state: HomeUiState, actions: HomeActions = HomeActions()) = compose.setContent {
        WateriTheme { HomeContent(state, tiltDegrees = { 0f }, actions = actions) }
    }

    @Test
    fun `character hero speaks the amount and exposes a progress range`() {
        show(state)
        compose.onNode(hasContentDescription("of 2,700 ml, 34%", substring = true))
            .assert(hasProgress(0.34f))
    }

    @Test
    fun `the character and the companion picker have distinct labels`() {
        show(state.copy(character = CharacterId("female1")))
        compose.onNodeWithContentDescription("Lulu, Axolotl").assertHasClickAction()
        compose.onNodeWithContentDescription("Choose a companion").assertHasClickAction()
    }

    @Test
    fun `ring hero speaks the amount and exposes a progress range`() {
        show(state.copy(layout = HomeLayout.RING))
        compose.onNode(hasContentDescription("920 ml of 2,700 ml, 34%"))
            .assert(hasProgress(0.34f))
    }

    @Test
    fun `ring cups read Log volume of name and log on click`() {
        var logged: Cup? = null
        show(state.copy(layout = HomeLayout.RING), HomeActions(onLogCup = { logged = it }))
        // TalkBack's double tap runs the node's click action rather than touching its centre.
        compose.onNodeWithContentDescription("Log 250 ml of Water").assertHasClickAction()
            .performSemanticsAction(SemanticsActions.OnClick)
        assertThat(logged?.id).isEqualTo(1L)
    }

    @Test
    fun `grid cups read Log volume of name`() {
        show(state.copy(layout = HomeLayout.GRID, grid = HomeGridState(DefaultCups.all, emptyList())))
        compose.onNodeWithContentDescription("Log 250 ml of Water").assertHasClickAction()
    }

    @Test
    fun `the undo notice stays above quick add and never moves the cups`() {
        val visible = mutableStateOf(false)
        compose.setContent {
            WateriTheme {
                HomeContent(state, tiltDegrees = { 0f }, actions = HomeActions()) {
                    if (visible.value) Text("Undo", Modifier.height(72.dp))
                }
            }
        }
        val firstCup = compose.onNodeWithContentDescription("Log 250 ml of Water")
        val before = firstCup.fetchSemanticsNode().boundsInRoot
        compose.runOnIdle { visible.value = true }
        val undo = compose.onNodeWithText("Undo").fetchSemanticsNode().boundsInRoot
        val after = firstCup.fetchSemanticsNode().boundsInRoot
        assertThat(after).isEqualTo(before)
        assertThat(undo.bottom).isAtMost(after.top)
    }

    @Test
    @Config(qualifiers = "w840dp-h390dp-land")
    fun `wide screens put the cups beside the companion`() {
        show(state)
        val figure = compose.onNode(hasContentDescription("of 2,700 ml, 34%", substring = true))
            .assertIsDisplayed().getBoundsInRoot()
        val firstCup = compose.onNodeWithContentDescription("Log 250 ml of Water")
            .assertIsDisplayed().getBoundsInRoot()
        assertThat(figure.right.value).isAtMost(firstCup.left.value)
        compose.onNodeWithText("Log a drink").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w1200dp-h800dp-land")
    fun `tablet has an editable log under quick add`() {
        val log = GridLog(
            73,
            "Smoothie",
            "smoothie",
            "#4fa84b",
            Milliliters(420.0),
            Milliliters(420.0),
            LocalTime.of(10, 20),
            16,
        )
        var edited: Long? = null
        show(state.copy(grid = HomeGridState(logs = listOf(log))), HomeActions(onEditLog = { edited = it }))
        val button = compose.onNodeWithText("Log a drink").assertIsDisplayed().getBoundsInRoot()
        val heading = compose.onNodeWithText("Drink log").assertIsDisplayed().getBoundsInRoot()
        assertThat(heading.top.value).isAtLeast(button.bottom.value)
        compose.onNodeWithText("Smoothie ·", substring = true).assertIsDisplayed().assertHasClickAction()
            .performSemanticsAction(SemanticsActions.OnClick)
        assertThat(edited).isEqualTo(73L)
    }

    @Test
    fun `before the data arrives Home shows its title, no spinner and no amounts`() {
        show(HomeUiState())
        compose.onNodeWithText("Today").assertIsDisplayed()
        compose.onNodeWithContentDescription("Loading").assertDoesNotExist()
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).assertDoesNotExist()
        compose.onNodeWithText("Log a drink").assertDoesNotExist()
        compose.onNodeWithText("ml", substring = true).assertDoesNotExist()
    }

    @Test
    fun `log action and home shortcuts have labels`() {
        show(state)
        compose.onNodeWithText("Today").assertExists()
        compose.onNodeWithText("Log a drink").assertHasClickAction()
        compose.onNodeWithText("Edit cups").assertHasClickAction()
        compose.onNodeWithContentDescription("Reminders").assertHasClickAction()
        compose.onNodeWithContentDescription("Log 250 ml of Water").assertHasClickAction()
    }

    private fun hasProgress(current: Float) = SemanticsMatcher.expectValue(
        SemanticsProperties.ProgressBarRangeInfo,
        ProgressBarRangeInfo(current, 0f..1f),
    )
}

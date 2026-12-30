package com.wateri.feature.home

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** W5: wherever a drink counts for less than its volume, Home says so and explains why. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h1400dp-xhdpi")
class HomeCountsAsTest {
    @get:Rule
    val compose = createComposeRule()

    private val coffeeCup = DefaultCups.all.first().copy(
        id = 7,
        name = "Coffee",
        hydrationFactor = HydrationFactor(0.9),
    )
    private val coffeeLog =
        GridLog(1, "Coffee", "coffee", "#483521", Milliliters(250.0), Milliliters(225.0), LocalTime.of(8, 0), 8)
    private val waterLog =
        GridLog(2, "Water", "small_water", "#3498db", Milliliters(250.0), Milliliters(250.0), LocalTime.of(9, 0), 9)

    private fun show(grid: HomeGridState) = compose.setContent {
        WateriTheme {
            HomeContent(
                HomeUiState(loading = false, layout = HomeLayout.GRID, goal = Milliliters(2_700.0), grid = grid),
                tiltDegrees = { 0f },
                actions = HomeActions(),
            )
        }
    }

    @Test
    fun `a cup and a log that count differently say so`() {
        show(HomeGridState(listOf(coffeeCup), listOf(coffeeLog)))
        compose.onNodeWithContentDescription("Log 250 ml of Coffee, counts as 225 ml").assertHasClickAction()
        compose.onNodeWithText("Coffee · 250 ml · counts as 225 ml").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `the why button opens the drink explainer`() {
        show(HomeGridState(listOf(coffeeCup), listOf(coffeeLog)))
        compose.onNodeWithText("Why drinks count differently").performScrollTo().performClick()
        compose.onNodeWithText("250 ml of coffee counts as 225 ml", substring = true).assertIsDisplayed()
    }

    @Test
    fun `water only shows plain volumes and no explanation`() {
        show(HomeGridState(DefaultCups.all, listOf(waterLog)))
        compose.onNodeWithText("Water · 250 ml").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("counts as", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Why drinks count differently").assertDoesNotExist()
    }
}

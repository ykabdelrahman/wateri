package com.wateri.feature.settings

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wateri.core.designsystem.health.HydrationSources
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.feature.settings.about.AboutScreen
import com.wateri.feature.settings.drinks.DrinkGroups
import com.wateri.feature.settings.drinks.DrinkTypesContent
import com.wateri.feature.settings.drinks.DrinkTypesUiState
import com.wateri.feature.settings.profile.ProfileActions
import com.wateri.feature.settings.profile.ProfileContent
import com.wateri.feature.settings.profile.ProfileUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** W5 tester feedback: the goal explainer, the drink-factor explainer and the sources in About. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class SettingsHealthContentTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `profile opens how the goal is calculated, and its button opens the goal editor`() {
        compose.setContent {
            WateriTheme {
                ProfileContent(ProfileUiState(loading = false), ProfileActions(), onOpenCharacters = {}, onBack = {})
            }
        }
        compose.onNodeWithText("How your goal is calculated").performScrollTo().performClick()
        compose.onNodeWithText("Starting amount for an adult").assertIsDisplayed()
        compose.onNodeWithText("Not medical advice").performScrollTo().assertIsDisplayed()

        // The sheet's button (the Profile screen behind it has a row with the same title).
        compose.onAllNodesWithText("Set my own goal").onLast().performScrollTo().performClick()
        compose.onNodeWithText("Starting amount for an adult").assertDoesNotExist()
    }

    @Test
    fun `other drinks explains why drinks count differently`() {
        val all = DrinkCatalog.pickable(DrinkCatalog.all)
        val state = DrinkTypesUiState(
            loading = false,
            active = all.filter { it.isActive },
            catalogue = DrinkGroups.group(all),
        )
        compose.setContent { WateriTheme { DrinkTypesContent(state, { _, _ -> }, {}, {}, {}) } }
        compose.onNodeWithText("Alcohol").assertDoesNotExist()
        compose.onNodeWithText("Why drinks count differently").performScrollTo().performClick()
        compose.onNodeWithText("250 ml of coffee counts as 225 ml", substring = true).assertIsDisplayed()
    }

    @Test
    fun `search stays reachable when the drinks load and switching to reorder preserves the search`() {
        val state = mutableStateOf(DrinkTypesUiState())
        compose.setContent { WateriTheme { DrinkTypesContent(state.value, { _, _ -> }, {}, {}, {}) } }
        val all = DrinkCatalog.pickable(DrinkCatalog.all)
        val active = all.filter { it.isActive }
        compose.runOnIdle {
            state.value = DrinkTypesUiState(loading = false, active = active, catalogue = DrinkGroups.group(all))
        }
        compose.onNodeWithText("Find a drink").assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performTextInput("Coconut")
        compose.onNodeWithText("Coconut Water").assertIsDisplayed()
        compose.onNodeWithText("Reorder (${active.size})").performClick()
        compose.onNodeWithText("Selected drinks").assertIsDisplayed()
        compose.onNodeWithText("All drinks").performClick()
        compose.onNodeWithText("Coconut").assertIsDisplayed()
    }

    @Test
    fun `store-managed builds hide the app updates row`() {
        compose.setContent { WateriTheme { AboutScreen(onOpenUpdates = null, onBack = {}) } }
        compose.onNodeWithText("App updates").assertDoesNotExist()
    }

    @Test
    fun `about lists every source`() {
        compose.setContent { WateriTheme { AboutScreen(onOpenUpdates = {}, onBack = {}) } }
        compose.onNodeWithText("Scientific sources").performScrollTo().assertIsDisplayed()
        HydrationSources.all.forEach { compose.onNodeWithText(it.title).performScrollTo().assertIsDisplayed() }
    }
}

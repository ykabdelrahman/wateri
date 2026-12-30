package com.wateri.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.settings.cups.CupsUiState
import com.wateri.feature.settings.cups.MyCupsContent
import com.wateri.feature.settings.drinks.CustomDrinkActions
import com.wateri.feature.settings.drinks.CustomDrinkContent
import com.wateri.feature.settings.drinks.CustomDrinkUiState
import com.wateri.feature.settings.drinks.DrinkGroups
import com.wateri.feature.settings.drinks.DrinkTypesContent
import com.wateri.feature.settings.drinks.DrinkTypesUiState
import com.wateri.feature.settings.drinks.FactorSheet
import com.wateri.feature.settings.home.SettingsEntry
import com.wateri.feature.settings.home.SettingsSection
import com.wateri.feature.settings.navigation.CustomDrinkRoute
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** W4b settings clean-up: data rows, custom drinks, the factor example and the privacy policy. */
@RunWith(AndroidJUnit4::class)
class SettingsDataAboutContentTest {
    @get:Rule
    val compose = createComposeRule()

    private val mint = DrinkType(99, "Mint water", "glass", "#00ff99", HydrationFactor(1.0), 0.0, true, 60, true)

    @Test
    fun `reset data is the last data row and nothing shares the app`() {
        val data = SettingsEntry.entries.filter { it.section == SettingsSection.DATA }
        assertThat(data.last()).isEqualTo(SettingsEntry.RESET_DATA)
        assertThat(SettingsEntry.entries.map { it.name }).doesNotContain("SHARE_APP")
    }

    @Test
    fun `an existing custom drink can be deleted and has no caffeine row`() {
        compose.setContent {
            WateriTheme {
                CustomDrinkContent(
                    CustomDrinkUiState(loading = false, isNew = false, name = "Mint water", canDelete = true),
                    CustomDrinkActions(),
                    onBack = {},
                )
            }
        }
        compose.onNodeWithText("Edit drink").assertIsDisplayed()
        compose.onNodeWithText("Delete drink").performScrollTo().performClick()
        compose.onNodeWithText("Delete “Mint water”?").assertIsDisplayed()
        compose.onNodeWithText("Caffeine").assertDoesNotExist()
    }

    @Test
    fun `a new custom drink has no delete row`() {
        compose.setContent {
            WateriTheme { CustomDrinkContent(CustomDrinkUiState(loading = false), CustomDrinkActions(), onBack = {}) }
        }
        compose.onNodeWithText("Add custom drink").assertIsDisplayed()
        compose.onNodeWithText("Delete drink").assertDoesNotExist()
    }

    @Test
    fun `a custom drink row has its own edit button`() {
        var opened: Long? = null
        val all = DrinkCatalog.all + mint
        compose.setContent {
            WateriTheme {
                DrinkTypesContent(
                    DrinkTypesUiState(loading = false, active = listOf(mint), catalogue = DrinkGroups.group(all)),
                    onActive = { _, _ -> },
                    onReorder = {},
                    onOpenCustom = { opened = it },
                    onBack = {},
                )
            }
        }
        compose.onNodeWithContentDescription("Edit Mint water").performScrollTo().performClick()
        assertThat(opened).isEqualTo(mint.id)
        compose.onNodeWithText("Add custom drink").performScrollTo().performClick()
        assertThat(opened).isEqualTo(CustomDrinkRoute.NEW)
    }

    @Test
    fun `cup handles can move an item with a tap and hide impossible moves`() {
        var ids = emptyList<Long>()
        compose.setContent {
            WateriTheme {
                MyCupsContent(CupsUiState(loading = false, cups = DefaultCups.all), {}, { ids = it }, {})
            }
        }
        compose.onNodeWithContentDescription("Move Water 250 ml").performScrollTo().performClick()
        compose.onNodeWithText("Move up").assertDoesNotExist()
        compose.onNodeWithText("Move down").performClick()
        compose.runOnIdle { assertThat(ids).containsExactly(2L, 1L, 3L, 4L).inOrder() }
    }

    @Test
    fun `the factor example follows the unit`() {
        compose.setContent { WateriTheme { FactorSheet(0.9, VolumeUnit.US_OZ, onConfirm = {}, onDismiss = {}) } }
        compose.onNodeWithText("8 oz counts as 7.2 oz toward your goal").assertIsDisplayed()
    }
}

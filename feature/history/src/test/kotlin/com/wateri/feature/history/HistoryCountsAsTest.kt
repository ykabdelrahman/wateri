package com.wateri.feature.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.history.component.LogsCard
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** W5: History rows say what a drink counted for when its factor is not 1, and explain why. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class HistoryCountsAsTest {
    @get:Rule
    val compose = createComposeRule()

    private val formats = HistoryFormats(Locale.US, is24Hour = false, unit = VolumeUnit.ML)
    private val coffee =
        LogItem(1, "Coffee", "coffee", "#483521", Milliliters(250.0), LocalTime.of(8, 0), 0.08, Milliliters(225.0))
    private val water = LogItem(2, "Water", "small_water", "#3498db", Milliliters(250.0), LocalTime.of(9, 0), 0.09)

    @Test
    fun `the row item carries what the log counted for`() {
        val log = DrinkLog(
            id = 1,
            loggedAt = Instant.parse("2026-10-21T08:00:00Z"),
            volume = Milliliters(250.0),
            hydrated = Milliliters(225.0),
            drinkTypeId = 1,
            cupName = "Coffee",
            cupIcon = "coffee",
            cupColorHex = "#483521",
            hydrationFactor = HydrationFactor(0.9),
            source = DrinkLogSource.APP,
        )
        val item = LogItems.of(log, emptyMap(), Milliliters(2_500.0), ZoneOffset.UTC)
        assertThat(item.hydrated).isEqualTo(Milliliters(225.0))
        assertThat(item.volume).isEqualTo(Milliliters(250.0))
    }

    @Test
    fun `a coffee row says counts as, in text and to TalkBack`() {
        compose.setContent { WateriTheme { LogsCard(listOf(coffee), formats, {}, explainFactors = true) } }
        compose.onNodeWithText("Coffee · 250 ml · counts as 225 ml", useUnmergedTree = true).assertIsDisplayed()
        compose.onNode(hasContentDescription("Coffee, 250 ml · counts as 225 ml at", substring = true))
            .assertIsDisplayed()
        compose.onNodeWithText("Why drinks count differently").performClick()
        compose.onNodeWithText("250 ml of coffee counts as 225 ml", substring = true).assertIsDisplayed()
    }

    @Test
    fun `water rows stay plain and offer no explanation`() {
        compose.setContent { WateriTheme { LogsCard(listOf(water), formats, {}, explainFactors = true) } }
        compose.onNodeWithText("Water · 250 ml", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithText("Why drinks count differently").assertDoesNotExist()
    }
}

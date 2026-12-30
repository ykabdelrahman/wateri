package com.wateri.core.designsystem.health

import android.content.Intent
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.text.CountsAs
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.GoalBreakdown
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class HealthExplainersTest {
    @get:Rule
    val compose = createComposeRule()

    private val profile = Profile(
        name = "",
        gender = Gender.PREGNANT,
        weightKg = 70.0,
        weightUnit = WeightUnit.KG,
        activityLevel = ActivityLevel.SEDENTARY,
        climate = Climate.HOT,
        goal = Milliliters(2_900.0),
        goalIsManual = false,
        volumeUnit = VolumeUnit.ML,
        characterId = CharacterId.DEFAULT,
    )

    // 1780 + 140 + 0 + 0 + 300 + 500 = 2720; the formula's total is 2730, so a +10 ml rounding line shows.
    private val breakdown = GoalBreakdown(
        baselineMl = 1_779.8,
        weightMl = 141.4,
        activityMl = 0.0,
        sexMl = 0.0,
        pregnancyMl = 300.0,
        climateMl = 500.0,
        roundingMl = 8.8,
        total = Milliliters(2_730.0),
    )

    @Test
    fun `the goal sheet shows the user's own numbers and the disclaimer`() {
        var setOwn = 0
        compose.setContent {
            WateriTheme {
                GoalExplainerSheet(breakdown, profile, onDismiss = {}, onSetOwnGoal = { setOwn++ })
            }
        }
        compose.onNodeWithText("How your goal is calculated").assertIsDisplayed()
        compose.onNodeWithText("Your weight (70 kg)").assertIsDisplayed()
        compose.onNodeWithText("+140 ml").assertIsDisplayed()
        compose.onNodeWithText("Activity: Sedentary").assertIsDisplayed()
        compose.onNodeWithText("Pregnancy").assertIsDisplayed()
        compose.onNodeWithText("Climate: Hot").assertIsDisplayed()
        compose.onNodeWithText("Rounding").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("2,730 ml").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Not medical advice").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Set my own goal").performScrollTo().performClick()
        assertThat(setOwn).isEqualTo(1)
    }

    @Test
    fun `a manual goal is named and the sex line only shows for men`() {
        compose.setContent {
            WateriTheme {
                GoalExplainerSheet(breakdown, profile, onDismiss = {}, manualGoalMl = 3_000.0)
            }
        }
        compose.onNodeWithText("You set your own goal of 3,000 ml, so this suggestion is not in use.")
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("Sex: male").assertDoesNotExist()
        compose.onNodeWithText("Set my own goal").assertDoesNotExist()
    }

    @Test
    fun `a source opens in the browser`() {
        compose.setContent { WateriTheme { SourcesList(HydrationSources.about(SourceTopic.GOAL)) } }
        compose.onNodeWithText("Water, drinks and hydration").performClick()

        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val started = shadowOf(app).nextStartedActivity
        assertThat(started.action).isEqualTo(Intent.ACTION_VIEW)
        assertThat(started.dataString).isEqualTo(HydrationSources.all.first().url)
    }

    @Test
    fun `the drink sheet example follows the unit`() {
        compose.setContent { WateriTheme { DrinkFactorSheet(VolumeUnit.US_OZ, onDismiss = {}) } }
        compose.onNodeWithText("Why drinks count differently").assertIsDisplayed()
        compose.onNodeWithText("8 oz of coffee counts as 7.2 oz", substring = true).assertIsDisplayed()
        compose.onNodeWithText(HydrationSources.about(SourceTopic.DRINKS).first().title).performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun `the unchecked BHI study is cited as plain text, not a link`() {
        compose.setContent { WateriTheme { DrinkFactorSheet(VolumeUnit.ML, onDismiss = {}) } }
        compose.onNodeWithText("Maughan et al., American Journal of Clinical Nutrition · 2016")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHasNoClickAction()
        assertThat(HydrationSources.all.map { it.url }).doesNotContain("https://doi.org/10.3945/ajcn.115.114769")
        assertThat(HydrationSources.all.none { "doi.org" in it.url }).isTrue()
    }

    @Test
    fun `counts as appears only when the factor changed the amount`() {
        val res = ApplicationProvider.getApplicationContext<android.app.Application>().resources
        val coffee = CountsAs.format(res, Milliliters(250.0), Milliliters(225.0), VolumeUnit.ML, Locale.US)
        assertThat(coffee).isEqualTo("250 ml · counts as 225 ml")
        val water = CountsAs.format(res, Milliliters(250.0), Milliliters(250.0), VolumeUnit.ML, Locale.US)
        assertThat(water).isEqualTo("250 ml")
    }

    @Test
    fun `only checked links are listed, all https`() {
        assertThat(HydrationSources.all.map { it.url }).containsNoDuplicates()
        HydrationSources.all.forEach { assertThat(it.url).startsWith("https://") }
        SourceTopic.entries.forEach { assertThat(HydrationSources.about(it)).isNotEmpty() }
    }
}

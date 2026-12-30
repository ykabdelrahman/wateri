package com.wateri

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.domain.goal.GoalCalculator
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Fresh install (the orchestrator clears the app's data) → the whole onboarding with defaults
 * (Male, 70 kg, Sedentary, Temperate) → Home shows the selected companion and calculated goal.
 */
@RunWith(AndroidJUnit4::class)
class OnboardingSmokeTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val expectedGoal = GoalCalculator(
        Profile(
            name = "",
            gender = Gender.MALE,
            weightKg = 70.0,
            weightUnit = WeightUnit.KG,
            activityLevel = ActivityLevel.SEDENTARY,
            climate = Climate.TEMPERATE,
            goal = Milliliters(0.0),
            goalIsManual = false,
            volumeUnit = VolumeUnit.ML,
            characterId = CharacterId.DEFAULT,
        ),
    )

    private fun waitFor(matcher: SemanticsMatcher, timeoutMs: Long = 10_000) =
        compose.waitUntil(timeoutMs) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun tap(text: String) {
        waitFor(hasText(text))
        compose.onNodeWithText(text).performClick()
        compose.waitForIdle()
    }

    private fun next() = tap("Continue")

    @Test
    fun onboardingEndsOnHomeWithTheCalculatedGoal() {
        waitFor(hasText("Welcome to Wateri"), timeoutMs = 15_000)
        next() // welcome
        next() // reminders
        waitFor(hasText("Pick a companion"))
        tap("Lulu")
        next()
        next() // drinks
        waitFor(hasText("What is your name?"))
        next()
        tap("Male")
        next()
        waitFor(hasText("What is your weight?"))
        next()
        tap("Sedentary")
        next()
        waitFor(hasText("Choose your climate"))
        next()

        // Calculating advances by itself; the goal step shows the calculated number.
        val goalNumber = VolumeFormatter.formatNumber(expectedGoal, VolumeUnit.ML)
        waitFor(hasText("Your daily goal"), timeoutMs = 15_000)
        waitFor(hasText(goalNumber, substring = true))
        next()

        tap("Not now")
        waitFor(hasText("Start hydrating"))
        compose.onNodeWithText("Start hydrating").performClick()

        // Home's water waves animate forever, so Compose never goes idle there: stop the automatic
        // clock and step frames by hand instead of waiting for idle.
        compose.mainClock.autoAdvance = false
        val goalText = VolumeFormatter.format(expectedGoal, VolumeUnit.ML)
        val home = hasText(goalText, substring = true) or hasContentDescription(goalText, substring = true)
        val deadline = System.currentTimeMillis() + 15_000
        val companion = hasContentDescription("Lulu, Axolotl")
        while (compose.onAllNodes(home).fetchSemanticsNodes().isEmpty() ||
            compose.onAllNodes(companion).fetchSemanticsNodes().isEmpty()
        ) {
            check(System.currentTimeMillis() < deadline) { "Home never showed Lulu with $goalText" }
            compose.mainClock.advanceTimeBy(100)
        }
    }
}

package com.wateri.feature.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.goal.GoalCalculator
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.onboarding.step.GoalStep
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** W5: the goal reveal explains how the goal was calculated, from the user's own answers. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class GoalExplainerStepTest {
    @get:Rule
    val compose = createComposeRule()

    private val state = OnboardingUiState(
        step = OnboardingStep.GOAL,
        gender = Gender.MALE,
        weightKg = 82.0,
        activityLevel = ActivityLevel.MODERATE,
        climate = Climate.HOT,
    ).let { it.copy(goal = GoalCalculator(it.previewProfile)) }

    @Test
    fun `the breakdown adds up to the revealed goal`() {
        assertThat(state.goalBreakdown.total).isEqualTo(state.revealedGoal)
        assertThat(state.previewProfile.weightKg).isEqualTo(82.0)
        assertThat(state.copy(goalOverride = Milliliters(3_000.0)).previewProfile.goalIsManual).isTrue()
    }

    @Test
    fun `the goal step opens the explainer with the user's answers`() {
        compose.setContent { WateriTheme { GoalStep(state, OnboardingActions.None) } }
        compose.onNodeWithText("How is this calculated?").performClick()

        compose.onNodeWithText("How your goal is calculated").assertIsDisplayed()
        compose.onNodeWithText("Your weight (82 kg)").assertIsDisplayed()
        compose.onNodeWithText("Activity: Moderately active").assertIsDisplayed()
        compose.onNodeWithText("Sex: male").assertIsDisplayed()
        compose.onNodeWithText("Climate: Hot").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Not medical advice").performScrollTo().assertIsDisplayed()
    }
}

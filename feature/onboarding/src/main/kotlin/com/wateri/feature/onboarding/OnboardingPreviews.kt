package com.wateri.feature.onboarding

import androidx.compose.runtime.Composable
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.onboarding.step.PermissionContent

@ThemePreviews
@Composable
private fun OnboardingValuesPreview() = WateriTheme {
    OnboardingContent(OnboardingUiState(step = OnboardingStep.VALUES, valuePage = 1), OnboardingActions.None)
}

@ThemePreviews
@Composable
private fun OnboardingGenderPreview() = WateriTheme {
    OnboardingContent(OnboardingUiState(step = OnboardingStep.GENDER, gender = Gender.FEMALE), OnboardingActions.None)
}

@ThemePreviews
@Composable
private fun OnboardingClimatePreview() = WateriTheme {
    OnboardingContent(OnboardingUiState(step = OnboardingStep.CLIMATE, climate = Climate.HOT), OnboardingActions.None)
}

@ThemePreviews
@Composable
private fun OnboardingGoalPreview() = WateriTheme {
    OnboardingContent(
        OnboardingUiState(step = OnboardingStep.GOAL, goal = Milliliters(2_700.0)),
        OnboardingActions.None,
    )
}

@ThemePreviews
@Composable
private fun OnboardingPermissionPreview() = WateriTheme {
    PermissionContent(
        asked = true,
        notificationsOn = true,
        showExactCard = true,
        completing = false,
        onRequest = {},
        onLater = {},
        onOpenExact = {},
        onFinish = {},
    )
}

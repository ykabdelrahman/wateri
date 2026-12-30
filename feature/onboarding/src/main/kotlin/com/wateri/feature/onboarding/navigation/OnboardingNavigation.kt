package com.wateri.feature.onboarding.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wateri.feature.onboarding.OnboardingScreen
import kotlinx.serialization.Serializable

/** First-run flow; `:app` makes it the start destination until `AppSettings.onboardingCompleted`. */
@Serializable
data object OnboardingRoute

fun NavGraphBuilder.onboardingScreen(onFinished: () -> Unit) {
    composable<OnboardingRoute> { OnboardingScreen(onFinished = onFinished) }
}

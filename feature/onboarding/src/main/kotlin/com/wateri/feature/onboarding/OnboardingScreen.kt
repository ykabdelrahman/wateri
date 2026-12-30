package com.wateri.feature.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Wires [OnboardingViewModel] to [OnboardingContent]; calls [onFinished] once the profile is saved. */
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.finished) { if (state.finished) onFinished() }
    BackHandler(enabled = state.step > OnboardingStep.WELCOME) { viewModel.onBack() }
    val actions = remember(viewModel) {
        OnboardingActions(
            onContinue = viewModel::onContinue,
            onBack = { viewModel.onBack() },
            onValuePageChange = viewModel::onValuePageChange,
            onChooseCompanion = viewModel::onChooseCompanion,
            onSkipTour = viewModel::onSkipTour,
            onNameChange = viewModel::onNameChange,
            onGenderSelect = viewModel::onGenderSelect,
            onWeightChange = viewModel::onWeightChange,
            onWeightUnitChange = viewModel::onWeightUnitChange,
            onActivitySelect = viewModel::onActivitySelect,
            onClimateSelect = viewModel::onClimateSelect,
            onVolumeUnitChange = viewModel::onVolumeUnitChange,
            onGoalOverride = viewModel::onGoalOverride,
            onNotificationsAsked = viewModel::onNotificationsAsked,
        )
    }
    OnboardingContent(state, actions, modifier)
}

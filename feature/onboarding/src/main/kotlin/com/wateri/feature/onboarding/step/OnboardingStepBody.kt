package com.wateri.feature.onboarding.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.onboarding.OnboardingActions
import com.wateri.feature.onboarding.OnboardingStep
import com.wateri.feature.onboarding.OnboardingUiState

/** Picks the body composable for [step]. */
@Composable
internal fun OnboardingStepBody(
    step: OnboardingStep,
    state: OnboardingUiState,
    actions: OnboardingActions,
    modifier: Modifier = Modifier,
) {
    when (step) {
        OnboardingStep.WELCOME -> WelcomeStep(modifier)

        OnboardingStep.VALUES -> ValuesStep(state, actions, modifier)

        OnboardingStep.NAME -> NameStep(
            state.name,
            actions.onNameChange,
            actions.onContinue,
            modifier,
            state.characterId,
        )

        OnboardingStep.GENDER -> GenderStep(state.gender, actions.onGenderSelect, modifier)

        OnboardingStep.WEIGHT -> WeightStep(
            state.weightKg,
            state.weightUnit,
            actions.onWeightChange,
            actions.onWeightUnitChange,
            modifier,
        )

        OnboardingStep.ACTIVITY -> ActivityStep(state.activityLevel, actions.onActivitySelect, modifier)

        OnboardingStep.CLIMATE -> ClimateStep(state.climate, actions.onClimateSelect, modifier)

        OnboardingStep.CALCULATING -> CalculatingStep(state.checksDone, modifier, state.characterId)

        OnboardingStep.GOAL -> GoalStep(state, actions, modifier)

        OnboardingStep.PERMISSIONS -> PermissionStep(
            companion = state.characterId,
            asked = state.notificationsAsked,
            completing = state.completing,
            onAsked = actions.onNotificationsAsked,
            onFinish = actions.onContinue,
            modifier = modifier,
        )
    }
}

/** Centered question + explanation used at the top of every question step. */
@Composable
internal fun StepHeader(title: String, body: String, modifier: Modifier = Modifier, centered: Boolean = false) {
    val colors = WateriTheme.colors
    Column(
        modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            title,
            style = WateriTheme.typography.headline.copy(lineBreak = LineBreak.Heading),
            color = colors.text,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            body,
            style = WateriTheme.typography.body.copy(lineBreak = LineBreak.Paragraph),
            color = colors.textMuted,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        )
    }
}

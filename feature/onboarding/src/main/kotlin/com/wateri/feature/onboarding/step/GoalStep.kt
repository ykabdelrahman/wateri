package com.wateri.feature.onboarding.step

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.health.GoalExplainerSheet
import com.wateri.core.designsystem.sound.LocalSoundPlayer
import com.wateri.core.designsystem.sound.WateriSound
import com.wateri.core.designsystem.text.unitSymbol
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.ConfettiOverlay
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.onboarding.OnboardingActions
import com.wateri.feature.onboarding.OnboardingUiState
import com.wateri.feature.onboarding.R

/** The reveal: celebrating mascot over a slow shine, confetti once, and the goal counting up to its value. */
@Composable
internal fun GoalStep(state: OnboardingUiState, actions: OnboardingActions, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    var unitSheet by rememberSaveable { mutableStateOf(false) }
    var goalSheet by rememberSaveable { mutableStateOf(false) }
    var explainer by rememberSaveable { mutableStateOf(false) }
    val sounds = LocalSoundPlayer.current
    LaunchedEffect(Unit) { sounds.play(WateriSound.WIN) }
    Box(modifier) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        ) {
            Lagoon(
                Modifier.fillMaxWidth().height(190.dp).clip(WateriTheme.shapes.large),
                character = state.characterId,
            ) {
                Friend(state.characterId, Modifier.align(Alignment.Center).width(194.dp))
            }
            StepHeader(
                stringResource(R.string.onboarding_goal_title),
                stringResource(R.string.onboarding_goal_body),
                centered = true,
            )
            GoalNumber(
                state.revealedGoal,
                state.volumeUnit,
                Modifier.wateriClickable(onClickLabel = stringResource(R.string.onboarding_goal_edit)) {
                    goalSheet = true
                }.background(colors.card, WateriTheme.shapes.large).padding(horizontal = 16.dp, vertical = 6.dp),
            )
            SecondaryButton(stringResource(R.string.onboarding_change_unit), onClick = { unitSheet = true })
            SecondaryButton(stringResource(R.string.onboarding_goal_how), onClick = { explainer = true }, quiet = true)
        }
        ConfettiOverlay(trigger = Unit, modifier = Modifier.fillMaxSize())
    }
    if (unitSheet) {
        UnitSheet(state.volumeUnit, onSelect = actions.onVolumeUnitChange, onDismiss = { unitSheet = false })
    }
    if (explainer) {
        GoalExplainerSheet(
            breakdown = state.goalBreakdown,
            profile = state.previewProfile,
            onDismiss = { explainer = false },
            manualGoalMl = state.goalOverride?.value,
            onSetOwnGoal = {
                explainer = false
                goalSheet = true
            },
        )
    }
    if (goalSheet) {
        GoalSheet(
            unit = state.volumeUnit,
            current = state.revealedGoal,
            onConfirm = actions.onGoalOverride,
            onDismiss = { goalSheet = false },
        )
    }
}

/** Counts from zero on first show (ease-out, 900 ms), then follows unit / override changes instantly. */
@Composable
private fun GoalNumber(goal: Milliliters, unit: VolumeUnit, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    val count = remember { Animatable(if (motion.reduced) goal.value.toFloat() else 0f) }
    LaunchedEffect(goal) {
        if (count.value == 0f && !motion.reduced) {
            count.animateTo(goal.value.toFloat(), tween(900, easing = motion.easeOut))
        } else {
            count.snapTo(goal.value.toFloat())
        }
    }
    Row(
        modifier.padding(8.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            VolumeFormatter.formatNumber(
                Milliliters(count.value.toDouble()),
                unit,
                LocalConfiguration.current.locales[0],
            ),
            style = WateriTheme.typography.numberLarge,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 18.sp, maxFontSize = 48.sp),
            modifier = Modifier.weight(1f, fill = false),
            color = colors.text,
        )
        Text(
            unitSymbol(unit),
            style = WateriTheme.typography.title,
            color = colors.textMuted,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        Icon(
            painterResource(com.wateri.core.designsystem.R.drawable.ui_pencil),
            null,
            Modifier.padding(start = 8.dp, bottom = 10.dp).size(21.dp),
            tint = colors.primary,
        )
    }
}

@ThemePreviews
@Composable
private fun GoalStepPreview() = PreviewSurface {
    GoalStep(OnboardingUiState(goal = Milliliters(2_700.0)), OnboardingActions.None)
}

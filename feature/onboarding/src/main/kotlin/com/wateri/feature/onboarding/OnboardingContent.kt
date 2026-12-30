package com.wateri.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.StepProgressBar
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriMotion
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.sky
import com.wateri.feature.onboarding.step.OnboardingStepBody

/**
 * Stateless onboarding frame: back arrow + six-pill progress on top, the current step in the middle
 * (slides with the direction of travel), and the gradient "Continue" pill at the bottom.
 */
@Composable
fun OnboardingContent(state: OnboardingUiState, actions: OnboardingActions, modifier: Modifier = Modifier) {
    val motion = WateriTheme.motion
    val welcome = state.step == OnboardingStep.WELCOME
    Column(
        modifier
            .fillMaxSize()
            .background(if (welcome) WateriTheme.colors.sky else WateriTheme.colors.background)
            .statusBarsPadding()
            .background(WateriTheme.colors.background)
            .navigationBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (state.step >= OnboardingStep.VALUES) TopBar(state.step, actions)
        AnimatedContent(
            targetState = state.step,
            modifier = Modifier.weight(1f).widthIn(max = 600.dp).fillMaxWidth().clipToBounds(),
            transitionSpec = { stepTransition(state.forward, motion) },
            label = "onboardingStep",
        ) { step ->
            OnboardingStepBody(step, state, actions, Modifier.fillMaxSize())
        }
        AnimatedVisibility(
            visible = state.step.hasContinue,
            enter = fadeIn(motion.standard()),
            exit = fadeOut(motion.fast()),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            PillButton(
                text = stringResource(R.string.onboarding_continue),
                onClick = actions.onContinue,
                enabled = state.canContinue,
                loading = state.completing,
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            )
        }
    }
}

private val OnboardingStep.hasContinue: Boolean
    get() = this != OnboardingStep.CALCULATING && this != OnboardingStep.PERMISSIONS

@Composable
private fun TopBar(step: OnboardingStep, actions: OnboardingActions) {
    val colors = WateriTheme.colors
    val progress = step.progressIndex
    Row(
        Modifier.widthIn(max = 600.dp).fillMaxWidth().height(60.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            if (step.showsBack) {
                val label = stringResource(R.string.onboarding_back)
                Box(
                    Modifier.size(48.dp).wateriClickable(onClickLabel = label, onClick = actions.onBack)
                        .padding(3.dp).background(colors.card, WateriTheme.shapes.circle).semantics {
                            contentDescription = label
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(WateriIcons.Ui.back), null, Modifier.size(22.dp), tint = colors.text)
                }
            }
        }
        if (progress != null) {
            StepProgressBar(
                OnboardingStep.PROGRESS_STEPS,
                progress,
                Modifier.weight(1f).padding(start = 12.dp, end = 8.dp),
            )
        } else {
            Spacer(Modifier.weight(1f))
            if (step == OnboardingStep.VALUES) {
                SecondaryButton(stringResource(R.string.onboarding_skip_tour), actions.onSkipTour, quiet = true)
            }
        }
    }
}

private fun AnimatedContentTransitionScope<OnboardingStep>.stepTransition(
    forward: Boolean,
    motion: WateriMotion,
): ContentTransform {
    if (motion.reduced) return fadeIn(motion.fast()) togetherWith fadeOut(motion.fast())
    val direction = if (forward) 1 else -1
    val enter = slideInHorizontally(motion.standard()) { it * direction / 4 } + fadeIn(motion.standard())
    // Exit a touch faster than the entrance so the new step reads as the subject.
    val exit = slideOutHorizontally(motion.fast()) { -it * direction / 6 } + fadeOut(motion.fast())
    return enter togetherWith exit
}

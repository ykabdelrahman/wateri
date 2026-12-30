package com.wateri.feature.onboarding.step

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.ProgressDots
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.onboarding.OnboardingActions
import com.wateri.feature.onboarding.OnboardingUiState
import com.wateri.feature.onboarding.R

private val titles = listOf(
    R.string.onboarding_value_reminders_title,
    R.string.onboarding_value_tracking_title,
    R.string.onboarding_value_drinks_title,
)
private val bodies = listOf(
    R.string.onboarding_value_reminders_body,
    R.string.onboarding_value_tracking_body,
    R.string.onboarding_value_drinks_body,
)

@Composable
internal fun ValuesStep(state: OnboardingUiState, actions: OnboardingActions, modifier: Modifier = Modifier) {
    val page = state.valuePage
    val pager = rememberPagerState(initialPage = page) { OnboardingUiState.VALUE_PAGES }
    val motion = WateriTheme.motion
    LaunchedEffect(page) {
        if (pager.currentPage != page) {
            if (motion.reduced) pager.scrollToPage(page) else pager.animateScrollToPage(page)
        }
    }
    LaunchedEffect(pager) { snapshotFlow { pager.settledPage }.collect(actions.onValuePageChange) }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth()) { index ->
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val art = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                    .height((maxHeight * 0.59f).coerceIn(218.dp, 410.dp))
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    when (index) {
                        0 -> RemindersIllustration(art)
                        1 -> TrackingIllustration(state.characterId, actions.onChooseCompanion, art)
                        else -> DrinksIllustration(art)
                    }
                    StepHeader(
                        stringResource(titles[index]),
                        stringResource(bodies[index]),
                        Modifier.padding(top = 12.dp),
                        centered = true,
                    )
                }
            }
        }
        ProgressDots(OnboardingUiState.VALUE_PAGES, pager.currentPage, Modifier.padding(vertical = 16.dp))
    }
}

@ThemePreviews
@Composable
private fun ValuesStepPreview() = PreviewSurface { ValuesStep(OnboardingUiState(), OnboardingActions.None) }

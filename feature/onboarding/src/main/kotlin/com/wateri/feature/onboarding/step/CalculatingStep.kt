package com.wateri.feature.onboarding.step

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.appearance.CharacterId
import com.wateri.feature.onboarding.R

private val checks = listOf(
    R.string.onboarding_check_analyzing,
    R.string.onboarding_check_calculating,
    R.string.onboarding_check_reminders,
)

/** The 1.2 s checklist: each line spins, then flips to a check as [done] advances. */
@Composable
internal fun CalculatingStep(done: Int, modifier: Modifier = Modifier, companion: CharacterId = CharacterId.DEFAULT) {
    Column(
        modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Friend(companion, Modifier.width(184.dp), done / 3f)
        StepHeader(
            stringResource(R.string.onboarding_calculating_title),
            stringResource(R.string.onboarding_calculating_body),
            centered = true,
        )
        Column(
            Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            checks.forEachIndexed { index, label ->
                CheckRow(stringResource(label), state = (done - index).coerceIn(-1, 1))
            }
        }
    }
}

/** [state]: -1 not started (hidden), 0 working, 1 done. */
@Composable
private fun CheckRow(label: String, state: Int) {
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    val alpha by animateFloatAsState(if (state >= 0) 1f else 0f, motion.standard(), label = "checkAlpha")
    val lift by animateFloatAsState(
        if (state >= 0 ||
            motion.reduced
        ) {
            0f
        } else {
            1f
        },
        motion.standard(),
        label = "checkLift",
    )
    Row(
        Modifier.graphicsLayer {
            this.alpha = alpha
            translationY = lift * 8.dp.toPx()
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AnimatedContent(
            targetState = state > 0,
            transitionSpec = {
                (scaleIn(motion.fast(), initialScale = 0.7f) + fadeIn(motion.fast())) togetherWith
                    fadeOut(motion.fast())
            },
            label = "checkIcon",
        ) { complete ->
            Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                if (complete) {
                    Box(
                        Modifier.size(24.dp).clip(WateriTheme.shapes.circle).background(colors.primary),
                        Alignment.Center,
                    ) {
                        Icon(painterResource(WateriIcons.Ui.check), null, Modifier.size(16.dp), tint = colors.onPrimary)
                    }
                } else {
                    CircularProgressIndicator(
                        Modifier.size(20.dp),
                        color = colors.primary,
                        trackColor = colors.track,
                        strokeWidth = 2.5.dp,
                    )
                }
            }
        }
        Text(label, style = WateriTheme.typography.body, color = if (state > 0) colors.text else colors.textMuted)
    }
}

@ThemePreviews
@Composable
private fun CalculatingStepPreview() = PreviewSurface { CalculatingStep(done = 1) }

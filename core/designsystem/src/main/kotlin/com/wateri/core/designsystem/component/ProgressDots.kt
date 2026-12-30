package com.wateri.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.theme.WateriTheme

/** Carousel position dots (intro pages, ring cards); the current dot stretches into a short pill. */
@Composable
fun ProgressDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    val description = stringResource(R.string.ds_page_of, current + 1, count)
    Row(
        modifier = modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(count) { index ->
            val active = index == current
            val width by animateDpAsState(if (active) 20.dp else 6.dp, motion.standard(), label = "dotWidth")
            val color by animateColorAsState(if (active) colors.primary else colors.outline, motion.fast(), "dot")
            Box(
                Modifier
                    .height(6.dp)
                    .width(width)
                    .clip(WateriTheme.shapes.pill)
                    .background(color),
            )
        }
    }
}

/**
 * Onboarding progress: one pill segment per step, filled up to and including [current]. Newly
 * reached segments fill left→right so moving forward feels like progress, not a colour swap.
 */
@Composable
fun StepProgressBar(steps: Int, current: Int, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    val description = stringResource(R.string.ds_step_of, current + 1, steps)
    Row(
        modifier = modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(steps) { index ->
            val fill by animateFloatAsState(
                if (index <= current) 1f else 0f,
                motion.standard(),
                label = "stepFill",
            )
            Box(
                Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(WateriTheme.shapes.pill)
                    .background(colors.track),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(fill)
                        .height(6.dp)
                        .clip(WateriTheme.shapes.pill)
                        .background(colors.primary),
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun ProgressDotsPreview() = PreviewSurface {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ProgressDots(count = 5, current = 1)
        StepProgressBar(steps = 7, current = 2)
    }
}

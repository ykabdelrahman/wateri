package com.wateri.feature.home.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.home.HomeUiState
import com.wateri.feature.home.R

/** The precise percent stays visible even when the level has filled past the goal. */
@Composable
internal fun SummaryBar(state: HomeUiState) {
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    val locale = LocalConfiguration.current.locales[0]
    val shown by animateFloatAsState(
        state.progress,
        if (motion.reduced) motion.fast() else motion.fillSpring,
        label = "line",
    )
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            PercentFormatter.formatIsolated(state.percent / 100.0, locale),
            style = WateriTheme.typography.numberMedium,
            color = if (state.isGoalReached) colors.success else colors.primary,
            modifier = Modifier.clearAndSetSemantics {},
        )
        val fill = if (state.isGoalReached) colors.success else colors.primary
        Box(
            Modifier.weight(1f).height(11.dp).clip(WateriTheme.shapes.pill).background(colors.track)
                .drawBehind {
                    val width = size.width * shown.coerceIn(0f, 1f)
                    val start = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f
                    drawRoundRect(
                        fill,
                        topLeft = Offset(start, 0f),
                        size = size.copy(width = width),
                        cornerRadius = CornerRadius(size.height / 2),
                    )
                },
        )
        Text(
            if (state.isGoalReached) {
                stringResource(R.string.home_goal_reached)
            } else {
                stringResource(R.string.home_remaining, VolumeFormatter.format(state.remaining, state.unit, locale))
            },
            style = WateriTheme.typography.labelSmall,
            color = if (state.isGoalReached) colors.success else colors.textMuted,
        )
    }
}

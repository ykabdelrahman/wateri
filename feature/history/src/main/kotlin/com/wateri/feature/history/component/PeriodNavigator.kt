package com.wateri.feature.history.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.history.R

/**
 * ‹ period label ›. Next is disabled on the period containing today; when looking at the past, a quiet
 * "Back to today" link appears under the label.
 */
@Composable
internal fun PeriodNavigator(
    label: String,
    isCurrent: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onShowCurrent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        StepButton(WateriIcons.Ui.chevronLeft, stringResource(R.string.history_previous), true, onPrevious)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            val motion = WateriTheme.motion
            AnimatedContent(
                targetState = label,
                transitionSpec = { fadeIn(motion.fast()) togetherWith fadeOut(motion.fast()) },
                label = "periodLabel",
            ) { text ->
                Text(
                    text,
                    style = WateriTheme.typography.titleSmall,
                    color = colors.text,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            if (!isCurrent) {
                Text(
                    stringResource(R.string.history_back_to_today),
                    style = WateriTheme.typography.labelSmall,
                    color = colors.primary,
                    modifier = Modifier.minimumInteractiveComponentSize().wateriClickable(onClick = onShowCurrent),
                )
            }
        }
        StepButton(WateriIcons.Ui.chevronRight, stringResource(R.string.history_next), !isCurrent, onNext)
    }
}

@Composable
private fun StepButton(icon: Int, label: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = WateriTheme.colors
    Box(
        Modifier
            .size(48.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .wateriClickable(enabled = enabled, pressedScale = 0.9f, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(38.dp).clip(WateriTheme.shapes.circle).background(colors.card),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), null, Modifier.size(20.dp), tint = colors.text)
        }
    }
}

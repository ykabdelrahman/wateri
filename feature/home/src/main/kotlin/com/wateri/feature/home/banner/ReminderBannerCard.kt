package com.wateri.feature.home.banner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.home.R

/**
 * Non-blocking "Reminders may arrive late" card with one fix button per problem and a dismiss ✕. The buttons keep a
 * [md][com.wateri.core.designsystem.theme.WateriSpacing.md] gap and wrap (never clip) at large font scales and RTL.
 */
@Composable
internal fun ReminderBannerCard(
    banner: ReminderBanner,
    onFixExactAlarms: () -> Unit,
    onFixBattery: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    val body = when {
        banner.exactAlarmsOff && banner.batteryOptimised -> R.string.home_banner_body_both
        banner.exactAlarmsOff -> R.string.home_banner_body_exact
        else -> R.string.home_banner_body_battery
    }
    WateriCard(modifier.fillMaxWidth(), contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.home_banner_title),
                    style = WateriTheme.typography.titleSmall,
                    color = colors.warning,
                )
                Text(stringResource(body), style = WateriTheme.typography.bodySmall, color = colors.textMuted)
            }
            val dismiss = stringResource(R.string.home_banner_dismiss)
            Box(
                Modifier
                    .size(48.dp)
                    .wateriClickable(onClickLabel = dismiss, onClick = onDismiss)
                    .semantics { contentDescription = dismiss },
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(WateriIcons.Ui.close), null, Modifier.size(20.dp), tint = colors.textMuted)
            }
        }
        // Owner feedback (December 2026): the two fix buttons sat too close. A 12 dp gap side by side, and the same
        // gap when large text or Arabic wraps the second one onto its own line (it used to touch the first).
        val spacing = WateriTheme.spacing
        FlowRow(
            Modifier.padding(top = spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            if (banner.exactAlarmsOff) {
                SecondaryButton(
                    stringResource(R.string.home_banner_fix_exact),
                    onClick = onFixExactAlarms,
                )
            }
            if (banner.batteryOptimised) {
                SecondaryButton(
                    stringResource(R.string.home_banner_fix_battery),
                    onClick = onFixBattery,
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun ReminderBannerPreview() = PreviewSurface {
    ReminderBannerCard(ReminderBanner(exactAlarmsOff = true, batteryOptimised = true), {}, {}, {})
}

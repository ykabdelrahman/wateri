package com.wateri.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * One line of a settings group: optional leading icon, [title] + [subtitle], a muted [value]
 * ("ml, kg", "On") and a chevron when tappable. [trailing] replaces value+chevron (switches, badges).
 * Every feature is free, so there is deliberately no lock/premium state.
 */
@Composable
fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    leadingIcon: Int? = null,
    leadingTint: Color? = null,
    titleColor: Color? = null,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = WateriTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.wateriClickable(pressedScale = 0.985f, onClick = onClick) else Modifier)
            .heightIn(min = 60.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        } else if (leadingIcon != null) {
            val ink = leadingTint ?: colors.primary
            Icon(
                painterResource(leadingIcon),
                null,
                Modifier.size(36.dp)
                    .background(ink.copy(alpha = 0.11f), WateriTheme.shapes.small)
                    .padding(8.dp),
                tint = ink,
            )
            Spacer(Modifier.width(12.dp))
        }
        // At large text a value or switch beside the title squeezes it to a few letters per line ("Achieveme / nts"),
        // so it moves underneath.
        val stacked = (value != null || trailing != null) &&
            (LocalDensity.current.fontScale > STACK_FONT_SCALE || (value != null && value.length + title.length > 33))
        Column(Modifier.weight(1f)) {
            Text(title, style = WateriTheme.typography.label, color = titleColor ?: colors.text)
            if (subtitle != null) {
                Text(subtitle, style = WateriTheme.typography.bodySmall, color = colors.textMuted)
            }
            if (stacked) {
                if (trailing != null) {
                    Spacer(Modifier.height(4.dp))
                    trailing()
                } else if (value != null) {
                    Text(value, style = WateriTheme.typography.labelSmall, color = colors.textMuted)
                }
            }
        }
        if (trailing != null) {
            if (!stacked) {
                Spacer(Modifier.width(12.dp))
                trailing()
            }
        } else {
            if (value != null && !stacked) {
                Spacer(Modifier.width(12.dp))
                Text(
                    value,
                    style = WateriTheme.typography.bodySmall,
                    color = colors.textMuted,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 136.dp),
                )
            }
            if (onClick != null) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    painterResource(R.drawable.ui_chevron_right),
                    null,
                    Modifier.size(18.dp),
                    tint = colors.textSubtle,
                )
            }
        }
    }
}

/** From font size 1.3 (Android's steps: 1.15, 1.3, 1.5 …) a row's value or switch goes under its title. */
private const val STACK_FONT_SCALE = 1.25f

/** Hairline between rows inside a card, inset to align with row text. */
@Composable
fun SettingsDivider(modifier: Modifier = Modifier, inset: Boolean = false) {
    HorizontalDivider(
        modifier = modifier.padding(start = if (inset) 64.dp else 16.dp),
        thickness = 1.dp,
        color = WateriTheme.colors.divider,
    )
}

@ThemePreviews
@Composable
private fun SettingsRowPreview() = PreviewSurface {
    WateriCard(Modifier.fillMaxWidth()) {
        SettingsRow("Units", value = "ml, kg", leadingIcon = R.drawable.drink_glass, onClick = {})
        SettingsDivider(inset = true)
        SettingsRow("Reminders", subtitle = "Every 90 min, 8 AM – 10 PM", leadingIcon = R.drawable.ui_clock, onClick = {
        })
        SettingsDivider(inset = true)
        SettingsRow("Reset data", leadingIcon = R.drawable.ui_close, titleColor = WateriTheme.colors.danger, onClick = {
        })
    }
}

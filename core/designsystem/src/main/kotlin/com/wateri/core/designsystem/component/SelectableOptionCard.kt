package com.wateri.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * Large single-choice option (gender, activity level, climate, reminder type): icon, title, optional
 * subtitle and a check badge that pops in when [selected]. Unselected options show a hollow ring.
 */
@Composable
fun SelectableOptionCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: Int? = null,
    iconColor: Color? = null,
) {
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    val shape = WateriTheme.shapes.medium
    val bg by animateColorAsState(if (selected) colors.primaryContainer else colors.card, motion.fast(), "bg")
    val edge by animateColorAsState(if (selected) colors.primary else colors.divider, motion.fast(), "edge")
    val accent = iconColor?.let { if (colors.isDark) lerp(it, Color.White, 0.48f) else it } ?: colors.primary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .wateriSelectable(selected, role = Role.RadioButton, pressedScale = 0.98f, onClick = onClick)
            .clip(shape)
            .background(bg)
            .border(if (selected) 2.dp else 1.dp, edge, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                painterResource(icon),
                null,
                Modifier.size(44.dp).background(accent.copy(alpha = 0.12f), WateriTheme.shapes.circle).padding(10.dp),
                tint = accent,
            )
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = WateriTheme.typography.titleSmall,
                color = if (selected) colors.primary else colors.text,
            )
            if (subtitle != null) {
                Text(subtitle, style = WateriTheme.typography.bodySmall, color = colors.textMuted)
            }
        }
        Spacer(Modifier.width(8.dp))
        CheckBadge(selected)
    }
}

@Composable
private fun CheckBadge(selected: Boolean) {
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    Box(
        Modifier.size(24.dp).border(1.5.dp, colors.outline, WateriTheme.shapes.circle),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(motion.fast()) + scaleIn(motion.bounceSpring, initialScale = 0.6f),
            exit = fadeOut(motion.fast()) + scaleOut(motion.fast(), targetScale = 0.8f),
        ) {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(WateriTheme.shapes.circle)
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ui_check), null, Modifier.size(15.dp), tint = colors.onPrimary)
            }
        }
    }
}

@ThemePreviews
@Composable
private fun SelectableOptionCardPreview() = PreviewSurface {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SelectableOptionCard(
            "Sedentary",
            selected = true,
            onClick = {},
            subtitle = "Less than 30 minutes of exercise a day",
            icon = R.drawable.drink_water,
        )
        SelectableOptionCard("Very active", selected = false, onClick = {}, icon = R.drawable.drink_energy)
    }
}

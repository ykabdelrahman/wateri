package com.wateri.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * Single-select pill ("Water", "Coffee" on the log sheet; "kg"/"lbs" style choices). Selected chips
 * lift onto the card colour with an accent outline; [iconTint] colours the drink icon. Reads as a radio
 * button; for a chip that performs an action (insert a placeholder) use [ActionChip].
 */
@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Int? = null,
    iconTint: Color? = null,
) {
    val colors = WateriTheme.colors
    val motion = WateriTheme.motion
    val container by animateColorAsState(
        if (selected) colors.primaryContainer else colors.card,
        motion.fast(),
        "chipBg",
    )
    val border by animateColorAsState(if (selected) colors.primary else colors.outline, motion.fast(), "chipBorder")
    ChipBody(
        label = label,
        interaction = Modifier.wateriSelectable(
            selected = selected,
            role = Role.RadioButton,
            pressedScale = CHIP_PRESS_SCALE,
            onClick = onClick,
        ),
        container = container,
        border = border,
        content = if (selected) colors.primary else colors.text,
        modifier = modifier,
        icon = icon,
        iconTint = iconTint,
    )
}

/** Unselected-looking pill that does one thing when tapped (a button for screen readers, no selected state). */
@Composable
fun ActionChip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: Int? = null) {
    val colors = WateriTheme.colors
    ChipBody(
        label = label,
        interaction = Modifier.wateriClickable(pressedScale = CHIP_PRESS_SCALE, onClick = onClick),
        container = colors.surfaceVariant,
        border = Color.Transparent,
        content = colors.textMuted,
        modifier = modifier,
        icon = icon,
        iconTint = null,
    )
}

/** [interaction] sits after the 48 dp target and before clip/background/border, so the press scale covers it all. */
@Composable
private fun ChipBody(
    label: String,
    modifier: Modifier,
    interaction: Modifier,
    container: Color,
    border: Color,
    content: Color,
    icon: Int?,
    iconTint: Color?,
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .then(interaction)
            .clip(WateriTheme.shapes.medium)
            .background(container)
            .border(1.5.dp, border, WateriTheme.shapes.medium)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(painterResource(icon), null, Modifier.size(18.dp), tint = iconTint ?: WateriTheme.colors.primary)
            Spacer(Modifier.width(6.dp))
        }
        Text(
            label,
            style = WateriTheme.typography.labelSmall,
            color = content,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private const val CHIP_PRESS_SCALE = 0.96f

@ThemePreviews
@Composable
private fun ChoiceChipPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoiceChip("Water", selected = true, onClick = {}, icon = R.drawable.drink_water)
        ChoiceChip("Coffee", selected = false, onClick = {
        }, icon = R.drawable.drink_coffee, iconTint = Color(0xFF6D4C41))
        ChoiceChip("Tea", selected = false, onClick = {})
        ActionChip("#goal", onClick = {})
    }
}

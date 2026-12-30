package com.wateri.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme

/** Keep keyboard and switch navigation visible even on controls with no ripple. */
@Composable
private fun Modifier.keyboardFocus(source: InteractionSource): Modifier {
    val focused by source.collectIsFocusedAsState()
    return if (focused) {
        // Two tones keep the focus ring legible on filled buttons, cards and arbitrary user colours.
        border(2.dp, WateriTheme.colors.text, WateriTheme.shapes.small)
            .border(4.dp, WateriTheme.colors.background, WateriTheme.shapes.small)
    } else {
        this
    }
}

/** Scales to [pressedScale] and dims slightly while [interactionSource] is pressed. */
fun Modifier.pressFeedback(interactionSource: InteractionSource, pressedScale: Float = 0.97f): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val motion = WateriTheme.motion
    val target = if (pressed && !motion.reduced) pressedScale else 1f
    val scale by animateFloatAsState(target, motion.pressSpring, label = "pressScale")
    val alpha by animateFloatAsState(if (pressed) 0.88f else 1f, motion.fast(), label = "pressAlpha")
    graphicsLayer {
        scaleX = scale
        scaleY = scale
        this.alpha = alpha
    }
}

/**
 * The house click: press scale + dim instead of a ripple, with the given semantic [role]. Use it for
 * every custom pressable so the whole app answers touches the same way. Selectors use [wateriSelectable]
 * and switches/checkboxes [wateriToggleable]. Put these modifiers BEFORE `clip` / `background` / `border`
 * so the press scale covers the whole visual, not just the content inside it.
 */
fun Modifier.wateriClickable(
    enabled: Boolean = true,
    role: Role = Role.Button,
    onClickLabel: String? = null,
    pressedScale: Float = 0.97f,
    onClick: () -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    this
        .keyboardFocus(source)
        .pressFeedback(source, pressedScale)
        .clickable(
            interactionSource = source,
            indication = null,
            enabled = enabled,
            onClickLabel = onClickLabel,
            role = role,
            onClick = onClick,
        )
}

/**
 * Ripple-free `selectable` (one option of a group: tabs, chips, radio rows). The selection animation of the
 * widget itself is the feedback; [pressedScale] adds the house press scale + dim, and `1f` turns it off
 * entirely (SegmentedTabs, whose sliding thumb already answers the touch).
 */
fun Modifier.wateriSelectable(
    selected: Boolean,
    enabled: Boolean = true,
    role: Role = Role.RadioButton,
    pressedScale: Float = 0.97f,
    onClick: () -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    this
        .keyboardFocus(source)
        .then(if (pressedScale < 1f) Modifier.pressFeedback(source, pressedScale) else Modifier)
        .selectable(
            selected = selected,
            interactionSource = source,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = onClick,
        )
}

/** Ripple-free `toggleable` (a whole row as one Switch / Checkbox node); see [wateriSelectable]. */
fun Modifier.wateriToggleable(
    value: Boolean,
    enabled: Boolean = true,
    role: Role = Role.Switch,
    pressedScale: Float = 0.97f,
    onValueChange: (Boolean) -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    this
        .keyboardFocus(source)
        .then(if (pressedScale < 1f) Modifier.pressFeedback(source, pressedScale) else Modifier)
        .toggleable(
            value = value,
            interactionSource = source,
            indication = null,
            enabled = enabled,
            role = role,
            onValueChange = onValueChange,
        )
}

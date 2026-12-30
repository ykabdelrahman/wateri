package com.wateri.feature.settings.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.wateriSelectable
import com.wateri.core.designsystem.component.wateriToggleable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * Row with a trailing check when [checked] (Week start, Units, active messages). [multiple] makes it a
 * checkbox for screen readers; otherwise it reads as one radio option of a group.
 */
@Composable
internal fun CheckRow(
    title: String,
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: Int? = null,
    multiple: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    val semantics = if (multiple) {
        Modifier.wateriToggleable(
            value = checked,
            role = Role.Checkbox,
            pressedScale = ROW_PRESS_SCALE,
            onValueChange = { onClick() },
        )
    } else {
        Modifier.wateriSelectable(
            selected = checked,
            role = Role.RadioButton,
            pressedScale = ROW_PRESS_SCALE,
            onClick = onClick,
        )
    }
    SettingsRow(
        title = title,
        subtitle = subtitle,
        leadingIcon = leadingIcon,
        leading = leading,
        modifier = modifier.then(semantics)
            .background(if (checked) WateriTheme.colors.primaryContainer.copy(alpha = 0.56f) else Color.Transparent),
        trailing = {
            val shape = if (multiple) RoundedCornerShape(7.dp) else WateriTheme.shapes.circle
            Box(
                Modifier.size(24.dp)
                    .background(if (checked) WateriTheme.colors.primary else Color.Transparent, shape)
                    .border(1.5.dp, if (checked) WateriTheme.colors.primary else WateriTheme.colors.outline, shape),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedVisibility(
                    visible = checked,
                    enter = fadeIn(WateriTheme.motion.fast()) + scaleIn(initialScale = 0.6f),
                    exit = fadeOut(WateriTheme.motion.fast()) + scaleOut(targetScale = 0.6f),
                ) {
                    Icon(
                        painterResource(WateriIcons.Ui.check),
                        null,
                        Modifier.size(16.dp),
                        tint = WateriTheme.colors.onPrimary,
                    )
                }
            }
        },
    )
}

/** Same press scale as a tappable SettingsRow. */
private const val ROW_PRESS_SCALE = 0.985f

package com.wateri.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.theme.WateriTheme

/**
 * Settings row with a switch. The whole row is the toggle target (one semantic node, role Switch, no
 * ripple), so the 48 dp touch floor holds even though the switch itself is visual only. [accessory] is drawn
 * before the switch for a separate control of its own (the trash button of a custom reminder); it must be
 * its own clickable node of at least 48 dp.
 */
@Composable
fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: Int? = null,
    enabled: Boolean = true,
    leadingTint: Color? = null,
    accessory: (@Composable () -> Unit)? = null,
) {
    val colors = WateriTheme.colors
    SettingsRow(
        title = title,
        subtitle = subtitle,
        leadingIcon = leadingIcon,
        leadingTint = leadingTint,
        modifier = modifier.wateriToggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            pressedScale = 0.985f,
            onValueChange = onCheckedChange,
        ),
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                accessory?.invoke()
                Switch(
                    checked = checked,
                    onCheckedChange = null,
                    enabled = enabled,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = colors.primary,
                        checkedThumbColor = colors.onPrimary,
                        checkedBorderColor = colors.primary,
                        uncheckedTrackColor = colors.textSubtle,
                        uncheckedThumbColor = colors.background,
                        uncheckedBorderColor = colors.textSubtle,
                    ),
                )
            }
        },
    )
}

@ThemePreviews
@Composable
private fun ToggleRowPreview() = PreviewSurface {
    WateriCard(Modifier.fillMaxWidth()) {
        Column {
            ToggleRow("Water fill tilt", checked = true, onCheckedChange = {}, leadingIcon = R.drawable.drink_water)
            SettingsDivider(inset = true)
            ToggleRow("Shake to undo", checked = false, onCheckedChange = {}, leadingIcon = R.drawable.ui_undo)
        }
    }
}

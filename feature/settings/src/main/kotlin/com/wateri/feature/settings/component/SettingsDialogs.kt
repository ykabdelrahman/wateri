package com.wateri.feature.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.settings.R

/** A decision that must interrupt (reset, restore, delete). [destructive] colours the confirm action. */
@Composable
internal fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    val colors = WateriTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        shape = WateriTheme.shapes.large,
        icon = if (destructive) {
            {
                Icon(
                    painterResource(WateriIcons.Ui.trash),
                    null,
                    Modifier.size(52.dp)
                        .background(colors.danger.copy(alpha = 0.11f), WateriTheme.shapes.circle)
                        .padding(13.dp),
                    tint = colors.danger,
                )
            }
        } else {
            null
        },
        title = { Text(title, style = WateriTheme.typography.title, color = colors.text) },
        text = { Text(message, style = WateriTheme.typography.body, color = colors.textMuted) },
        confirmButton = {
            SecondaryButton(confirmLabel, onClick = onConfirm, destructive = destructive)
        },
        dismissButton = {
            SecondaryButton(stringResource(R.string.settings_cancel), onClick = onDismiss, quiet = true)
        },
    )
}

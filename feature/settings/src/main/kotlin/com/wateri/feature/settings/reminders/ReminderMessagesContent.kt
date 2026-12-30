package com.wateri.feature.settings.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.component.ActionChip
import com.wateri.core.designsystem.component.SettingsDivider
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.reminder.ReminderMessageFormatter
import com.wateri.core.model.reminder.ReminderMessage
import com.wateri.core.model.reminder.ReminderPlaceholders
import com.wateri.core.notifications.notification.DefaultReminderTexts
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.CheckRow
import com.wateri.feature.settings.component.ConfirmDialog
import com.wateri.feature.settings.component.DividedRows
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold
import com.wateri.feature.settings.component.TextEntrySheet

/**
 * Notification messages: tap to switch a message on or off (a random active one is sent), add your
 * own with placeholder chips, delete custom ones. Each row previews the message with the user's values.
 */
@Composable
internal fun ReminderMessagesContent(state: RemindersUiState, actions: ReminderActions, onBack: () -> Unit) {
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<ReminderMessage?>(null) }
    val formatter = remember { ReminderMessageFormatter(formatVolume = { v, unit -> VolumeFormatter.format(v, unit) }) }
    SettingsScaffold(stringResource(R.string.settings_notification_message), onBack) {
        state.settings.messages.firstOrNull { it.isActive }?.let { active ->
            MessagePreview(preview(formatter, active, state), state.sticker)
        }
        SettingsGroup(
            stringResource(R.string.settings_active_messages),
            footer = stringResource(R.string.settings_messages_footer),
        ) {
            DividedRows(state.settings.messages) { message ->
                MessageRow(message, preview(formatter, message, state), actions, onDelete = { deleting = message })
            }
            SettingsDivider()
            SettingsRow(
                stringResource(R.string.settings_add_message),
                leadingIcon = WateriIcons.Ui.add,
                titleColor = WateriTheme.colors.primary,
                onClick = { adding = true },
            )
        }
    }
    // The user typed this text, so one stray tap on the trash icon must not lose it.
    deleting?.let { message ->
        ConfirmDialog(
            title = stringResource(R.string.settings_delete_message_title),
            message = preview(formatter, message, state),
            confirmLabel = stringResource(R.string.settings_delete),
            onConfirm = {
                deleting = null
                actions.onDeleteMessage(message.id)
            },
            onDismiss = { deleting = null },
            destructive = true,
        )
    }
    if (adding) {
        TextEntrySheet(
            title = stringResource(R.string.settings_add_message),
            initial = "",
            placeholder = stringResource(R.string.settings_message_placeholder),
            maxLength = MessageDrafts.MAX_LENGTH,
            singleLine = false,
            insert = MessageDrafts::insert,
            onConfirm = {
                actions.onAddMessage(it)
                adding = false
            },
            onDismiss = { adding = false },
            belowField = { insert -> PlaceholderChips(insert) },
        )
    }
}

@Composable
private fun MessageRow(message: ReminderMessage, preview: String, actions: ReminderActions, onDelete: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CheckRow(
            title = preview,
            checked = message.isActive,
            onClick = { actions.onToggleMessage(message.id) },
            multiple = true,
            modifier = Modifier.weight(1f),
        )
        if (message.isCustom) {
            val label = stringResource(R.string.settings_delete_message)
            Icon(
                painterResource(WateriIcons.Ui.trash),
                null,
                tint = WateriTheme.colors.textMuted,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(48.dp)
                    .wateriClickable(pressedScale = 0.9f, onClick = onDelete)
                    .semantics { contentDescription = label }
                    .padding(14.dp),
            )
        }
    }
}

/** `#name, time to drink…` rendered as the user will read it (percentages at a typical mid-day value). */
@Composable
private fun preview(formatter: ReminderMessageFormatter, message: ReminderMessage, state: RemindersUiState): String {
    val resources = LocalResources.current
    return formatter.format(
        template = DefaultReminderTexts.text(resources, message),
        name = state.name.ifBlank { DefaultReminderTexts.defaultName(resources) },
        goal = state.goal,
        consumed = state.goal * PREVIEW_PROGRESS,
        remaining = state.goal * (1 - PREVIEW_PROGRESS),
        requiredPercent = PREVIEW_REQUIRED_PERCENT,
        unit = state.volumeUnit,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaceholderChips(insert: (String) -> Unit) {
    Text(
        stringResource(R.string.settings_placeholders_hint),
        style = WateriTheme.typography.caption,
        color = WateriTheme.colors.textMuted,
        modifier = Modifier.padding(horizontal = 20.dp),
    )
    FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ReminderPlaceholders.ALL.forEach { token ->
            ActionChip(label = token, onClick = { insert(token) })
        }
    }
}

private const val PREVIEW_PROGRESS = 0.4
private const val PREVIEW_REQUIRED_PERCENT = 50

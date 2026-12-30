package com.wateri.feature.settings.reminders

import android.content.ActivityNotFoundException
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.SettingsRow
import com.wateri.core.designsystem.component.ToggleRow
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.notifications.notification.NotificationSoundPreviewer
import com.wateri.core.notifications.notification.PreviewResult
import com.wateri.core.notifications.notification.SoundPreviewer
import com.wateri.core.notifications.permission.NotificationPermission
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.CheckRow
import com.wateri.feature.settings.component.DividedRows
import com.wateri.feature.settings.component.SettingsGroup
import com.wateri.feature.settings.component.SettingsScaffold

/**
 * Reminder sound and vibration. Tapping a sound previews it (exactly as the reminder channel will play it) and
 * selects it; the preview stops when the screen goes away. A note appears when the phone is muted.
 */
@Composable
internal fun NotificationSoundsContent(
    sound: ReminderSound,
    vibrate: Boolean,
    onSound: (ReminderSound) -> Unit,
    onVibrate: (Boolean) -> Unit,
    onBack: () -> Unit,
    previewer: SoundPreviewer = rememberSoundPreviewer(),
) {
    val context = LocalContext.current
    var muted by remember(previewer) { mutableStateOf(previewer.isMuted()) }
    DisposableEffect(previewer) { onDispose { previewer.stop() } }
    var play by remember { mutableIntStateOf(0) }
    val preview: (ReminderSound) -> Unit = { picked ->
        val result = previewer.preview(picked)
        muted = if (result == PreviewResult.SILENT) previewer.isMuted() else result == PreviewResult.MUTED
        play = if (result == PreviewResult.PLAYING) play + 1 else 0
    }
    val pick: (ReminderSound) -> Unit = { picked ->
        preview(picked)
        onSound(picked)
    }
    SettingsScaffold(stringResource(R.string.settings_notification_sounds), onBack) {
        SettingsSoundSample(sound, play) { preview(sound) }
        if (muted) MutedNote()
        SettingsGroup(title = stringResource(R.string.settings_sounds_group_wateri)) {
            SoundRows(ReminderSound.BUNDLED, sound, pick)
        }
        SettingsGroup(
            title = stringResource(R.string.settings_sounds_group_other),
            footer = stringResource(R.string.settings_sounds_footer),
        ) {
            SoundRows(listOf(ReminderSound.SYSTEM_DEFAULT, ReminderSound.SILENT), sound, pick)
        }
        SettingsGroup(title = null, footer = stringResource(R.string.settings_sound_vibrate_footer)) {
            ToggleRow(
                stringResource(R.string.settings_sound_vibrate),
                vibrate,
                onVibrate,
                leadingIcon = R.drawable.settings_ic_vibrate,
            )
        }
        SettingsGroup(title = null, footer = stringResource(R.string.settings_sounds_summary_note)) {
            SettingsRow(stringResource(R.string.settings_channel_settings), onClick = {
                try {
                    context.startActivity(NotificationPermission.reminderChannelSettingsIntent(context, sound, vibrate))
                } catch (_: ActivityNotFoundException) {
                    context.startActivity(NotificationPermission.appSettingsIntent(context))
                }
            })
        }
    }
}

@Composable
private fun SoundRows(sounds: List<ReminderSound>, selected: ReminderSound, onPick: (ReminderSound) -> Unit) {
    DividedRows(sounds) { item ->
        CheckRow(
            title = SoundLabels.text(item),
            checked = item == selected,
            leadingIcon = when (item) {
                ReminderSound.SILENT -> R.drawable.settings_ic_mute
                ReminderSound.SYSTEM_DEFAULT -> R.drawable.settings_ic_bell
                else -> if (item == selected) R.drawable.settings_ic_music else R.drawable.settings_ic_play
            },
            onClick = { onPick(item) },
        )
    }
}

@Composable
private fun MutedNote() {
    Text(
        stringResource(R.string.settings_sounds_muted),
        style = WateriTheme.typography.caption,
        color = WateriTheme.colors.warning,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .background(WateriTheme.colors.warning.copy(alpha = 0.1f), WateriTheme.shapes.medium)
            .padding(14.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** One previewer per screen visit; silent in Compose previews. */
@Composable
private fun rememberSoundPreviewer(): SoundPreviewer {
    val context = LocalContext.current
    val inspection = LocalInspectionMode.current
    return remember(context) { if (inspection) SoundPreviewer.None else NotificationSoundPreviewer(context) }
}

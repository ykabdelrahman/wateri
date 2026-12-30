package com.wateri.feature.settings.reminders

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.feature.settings.R

/** Display names of the reminder sounds. */
internal object SoundLabels {
    @StringRes
    fun nameRes(sound: ReminderSound): Int = when (sound) {
        ReminderSound.DROPLET -> R.string.settings_sound_droplet
        ReminderSound.TWO_DROPS -> R.string.settings_sound_two_drops
        ReminderSound.BUBBLES -> R.string.settings_sound_bubbles
        ReminderSound.STREAM -> R.string.settings_sound_stream
        ReminderSound.GLASS_BELL -> R.string.settings_sound_glass_bell
        ReminderSound.CHIME -> R.string.settings_sound_chime
        ReminderSound.MARIMBA -> R.string.settings_sound_marimba
        ReminderSound.PING -> R.string.settings_sound_ping
        ReminderSound.SYSTEM_DEFAULT -> R.string.settings_sound_default
        ReminderSound.SILENT -> R.string.settings_sound_silent
    }

    @Composable
    fun text(sound: ReminderSound): String = stringResource(nameRes(sound))
}

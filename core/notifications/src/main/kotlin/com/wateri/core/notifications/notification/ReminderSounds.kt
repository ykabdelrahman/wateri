package com.wateri.core.notifications.notification

import android.content.Context
import android.net.Uri
import android.provider.Settings
import androidx.annotation.RawRes
import androidx.core.net.toUri
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.notifications.R

/** The raw resource of a bundled tone (`notif_*.ogg`), null for [ReminderSound.SYSTEM_DEFAULT] / [ReminderSound.SILENT]. */
@get:RawRes
val ReminderSound.rawRes: Int?
    get() = when (this) {
        ReminderSound.DROPLET -> R.raw.notif_droplet
        ReminderSound.TWO_DROPS -> R.raw.notif_two_drops
        ReminderSound.BUBBLES -> R.raw.notif_bubbles
        ReminderSound.STREAM -> R.raw.notif_stream
        ReminderSound.GLASS_BELL -> R.raw.notif_glass_bell
        ReminderSound.CHIME -> R.raw.notif_chime
        ReminderSound.MARIMBA -> R.raw.notif_marimba
        ReminderSound.PING -> R.raw.notif_ping
        ReminderSound.SYSTEM_DEFAULT, ReminderSound.SILENT -> null
    }

/** The raw resource *name* of a bundled tone: `notif_<key>`. */
val ReminderSound.rawName: String? get() = if (isBundled) "notif_$key" else null

/**
 * What the reminder channel plays: `android.resource://<package>/raw/notif_<key>` for bundled tones (by name, not by
 * numeric id: the system stores this URI with the channel and numeric ids change between builds), the phone's
 * default notification tone, or null for [ReminderSound.SILENT].
 */
fun ReminderSound.uri(context: Context): Uri? = when {
    this == ReminderSound.SILENT -> null
    this == ReminderSound.SYSTEM_DEFAULT -> Settings.System.DEFAULT_NOTIFICATION_URI
    else -> "android.resource://${context.packageName}/raw/$rawName".toUri()
}

package com.wateri.core.notifications.permission

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.notifications.notification.NotificationChannels

/**
 * Runtime notification permission (Android 13+). The UI requests [PERMISSION] with an
 * `ActivityResultContracts.RequestPermission` launcher when [needsRuntimeRequest] is true.
 */
object NotificationPermission {
    /** Pass to the permission launcher; null below Android 13 (nothing to request). */
    val PERMISSION: String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.POST_NOTIFICATIONS else null

    fun isGranted(context: Context): Boolean {
        val runtime = PERMISSION == null ||
            ContextCompat.checkSelfPermission(context, PERMISSION) == PackageManager.PERMISSION_GRANTED
        return runtime && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun needsRuntimeRequest(context: Context): Boolean = PERMISSION != null &&
        ContextCompat.checkSelfPermission(context, PERMISSION) != PackageManager.PERMISSION_GRANTED

    /** The app's notification settings (when the user denied twice or disabled notifications there). */
    fun appSettingsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)

    /** The reminder channel's settings (sound, importance) for the current [sound] and [vibrate] choice. */
    fun reminderChannelSettingsIntent(context: Context, sound: ReminderSound, vibrate: Boolean): Intent =
        Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            .putExtra(Settings.EXTRA_CHANNEL_ID, NotificationChannels.reminderChannelId(sound, vibrate))
}

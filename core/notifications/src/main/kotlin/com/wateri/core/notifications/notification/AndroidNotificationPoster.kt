package com.wateri.core.notifications.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.wateri.core.common.R as CommonR
import com.wateri.core.common.locale.AppLocales
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.notifications.R
import com.wateri.core.notifications.alarm.ReminderIntents
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** The app supplies the same artwork used on Home without pulling Compose into the alarm module. */
fun interface ReminderSticker {
    fun render(character: CharacterId, side: Int): Bitmap
}

/** Builds and posts the reminder (sticker + up to three cup buttons), summary and achievement notifications. */
internal class AndroidNotificationPoster @Inject constructor(
    @ApplicationContext private val context: Context,
    private val channels: NotificationChannels,
    private val stickers: ReminderSticker,
) : NotificationPoster {
    private val manager = context.getSystemService(NotificationManager::class.java)

    override fun showReminder(content: ReminderContent) {
        val id = NotificationIds.REMINDER
        val builder = NotificationCompat.Builder(context, channels.ensureReminder(content.sound, content.vibrate))
            .setSmallIcon(CommonR.drawable.wateri_mark)
            .setContentTitle(content.title)
            .setContentText(content.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content.text))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(ReminderIntents.openApp(context))
        content.sticker?.let { character ->
            val size = context.resources.getDimensionPixelSize(android.R.dimen.notification_large_icon_width)
            builder.setLargeIcon(stickers.render(character, size.coerceAtLeast(1)))
        }
        content.actions.take(MAX_ACTIONS).forEachIndexed { slot, action ->
            builder.addAction(0, action.label, ReminderIntents.quickLog(context, action.cupId, id, slot))
        }
        post(id, builder.build())
    }

    override fun showSummary(content: SummaryContent) {
        channels.ensureStatic()
        val res = AppLocales.localized(context).resources
        val text = res.getString(
            R.string.notifications_summary_text,
            content.percent,
            content.consumed,
            content.goal,
        )
        val notification = NotificationCompat.Builder(context, NotificationChannels.SUMMARY)
            .setSmallIcon(CommonR.drawable.wateri_mark)
            .setContentTitle(res.getString(R.string.notifications_summary_title))
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(ReminderIntents.openApp(context))
            .build()
        post(NotificationIds.SUMMARY, notification)
    }

    override fun showAchievements(content: AchievementContent) {
        if (content.titles.isEmpty()) return
        channels.ensureStatic()
        val res = AppLocales.localized(context).resources
        val count = content.titles.size
        val title = res.getQuantityString(R.plurals.notifications_achievement_title, count, count)
        val builder = NotificationCompat.Builder(context, NotificationChannels.ACHIEVEMENTS)
            .setSmallIcon(CommonR.drawable.wateri_mark)
            .setContentTitle(title)
            .setContentText(content.titles.first())
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(ReminderIntents.openApp(context))
        if (count > 1) {
            builder.setStyle(NotificationCompat.InboxStyle().also { style -> content.titles.forEach(style::addLine) })
        }
        post(NotificationIds.ACHIEVEMENT, builder.build())
    }

    override fun cancel(notificationId: Int) = manager.cancel(notificationId)

    private fun post(id: Int, notification: Notification) {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) manager.notify(id, notification)
    }

    private companion object {
        const val MAX_ACTIONS = 3
    }
}

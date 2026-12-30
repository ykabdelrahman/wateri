package com.wateri.core.notifications.notification

import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.reminder.ReminderSound

/**
 * A quick-log button: logs cup [cupId]. [label] is the short button text ("250 ml"), [description] the full
 * "250 ml Water" (Android has no per-action content description, so it is kept for logs and future use).
 */
data class QuickLogAction(val cupId: Long, val label: String, val description: String = label)

/** Everything needed to post a reminder, already resolved from settings / profile / cups. */
data class ReminderContent(
    val title: String,
    val text: String,
    val actions: List<QuickLogAction>,
    val sticker: CharacterId?,
    val sound: ReminderSound,
    val vibrate: Boolean,
)

/** The end-of-day summary: "You reached [percent]% today ([consumed] of [goal])". */
data class SummaryContent(val percent: Int, val consumed: String, val goal: String)

/** Freshly unlocked achievements: [titles] in the app language, one per achievement (never empty). */
data class AchievementContent(val titles: List<String>)

/** Posts notifications; [AndroidNotificationPoster] is the real one, tests use a fake. */
interface NotificationPoster {
    fun showReminder(content: ReminderContent)

    fun showSummary(content: SummaryContent)

    /** "Achievement unlocked" on the achievements channel. */
    fun showAchievements(content: AchievementContent)

    fun cancel(notificationId: Int)
}

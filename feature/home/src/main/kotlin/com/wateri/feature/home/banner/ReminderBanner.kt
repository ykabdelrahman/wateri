package com.wateri.feature.home.banner

import java.time.Duration
import java.time.Instant

/** What stands between the user and on-time reminders; each problem gets its own fix button. */
data class ReminderBanner(val exactAlarmsOff: Boolean, val batteryOptimised: Boolean) {
    /** Identifies the set of problems, so a dismissal only snoozes the problems the user saw. */
    val problemKey: String
        get() = listOfNotNull(
            "exact".takeIf { exactAlarmsOff },
            "battery".takeIf { batteryOptimised },
        ).joinToString(",")
}

/** The last dismissal: when, and which problems were showing ([ReminderBanner.problemKey]). */
data class BannerDismissal(val at: Instant, val problemKey: String)

/**
 * "Reminders may arrive late" shows while exact alarms are not allowed or battery optimisation is on. Dismissing it hides those same problems for [SNOOZE]; a different set of problems shows it again at once.
 */
object ReminderBannerMapper {
    val SNOOZE: Duration = Duration.ofDays(1)

    fun map(
        exactAlarmsAllowed: Boolean,
        batteryOptimisationIgnored: Boolean,
        dismissal: BannerDismissal?,
        now: Instant,
    ): ReminderBanner? {
        val banner = ReminderBanner(
            exactAlarmsOff = !exactAlarmsAllowed,
            batteryOptimised = !batteryOptimisationIgnored,
        )
        if (banner.problemKey.isEmpty()) return null
        val snoozed = dismissal != null && dismissal.problemKey == banner.problemKey &&
            now.isBefore(dismissal.at.plus(SNOOZE))
        return banner.takeUnless { snoozed }
    }
}

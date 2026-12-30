package com.wateri.core.notifications.notification

import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.common.time.AppClock
import com.wateri.core.domain.hydration.HydrationMath
import com.wateri.core.domain.reminder.PlannedReminder
import com.wateri.core.domain.reminder.ReminderGate
import com.wateri.core.domain.reminder.ReminderMessageFormatter
import com.wateri.core.domain.reminder.RequiredPercent
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.reminder.ReminderType
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.notifications.diagnostics.REMINDERS
import com.wateri.core.notifications.diagnostics.forLog
import java.time.Duration
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

/** Text the handler needs from resources; [AndroidReminderStrings] reads them. */
interface ReminderStrings {
    val reminderTitle: String

    /** Used for `#name` when the profile has no name. */
    val defaultName: String

    /** A seed message text (English, as stored) in the app language; other text unchanged. */
    fun template(template: String): String

    /** A cup's stored name as shown to the user (built-in drink names are translated). */
    fun cupName(name: String): String

    fun quickLogLabel(volume: String, cupName: String): String
}

/**
 * What happens when an alarm is delivered: the fire-time gate, then the notification content.
 * Android-free apart from the [NotificationPoster] boundary, so it is unit-tested on the JVM.
 */
class ReminderFireHandler @Inject internal constructor(
    private val reminders: ReminderRepository,
    private val profiles: ProfileRepository,
    private val logs: DrinkLogRepository,
    private val cups: CupRepository,
    private val settings: SettingsRepository,
    private val poster: NotificationPoster,
    private val strings: ReminderStrings,
    private val clock: AppClock,
    private val formatter: ReminderMessageFormatter,
    private val diagnostics: DiagnosticsLog,
) {
    /** [armedInexact]: the alarm was armed without the exact-alarm grant, so it may arrive later (see the gate). */
    suspend fun onReminder(planned: PlannedReminder, armedInexact: Boolean = false): ReminderGate.Decision {
        val now = clock.now()
        val zone = clock.zone()
        val reminderSettings = reminders.getSettings()
        val profile = profiles.get()
        val consumed = logs.totalHydratedForDay(DayWindow.dayOf(now, profile.dayStartAt, zone))
        val progress = HydrationMath.percent(consumed, profile.goal)
        val decision = ReminderGate.shouldFire(
            now = now,
            planned = planned,
            settings = reminderSettings,
            progressPercent = progress,
            lastLoggedAt = logs.lastLoggedAt(),
            maxLateness = ReminderGate.maxLateness(armedInexact),
        )
        // Gate reason and lateness only: never the amounts or the message text below.
        diagnostics.info(
            REMINDERS,
            "alarm received: reminder ${planned.id} planned ${planned.at.forLog(zone)} " +
                "late ${Duration.between(planned.at, now).seconds}s gate=${decision.reason} inexact=$armedInexact",
        )
        if (!decision.fire) return decision
        val slots = if (reminderSettings.type == ReminderType.STATIC) reminders.getStaticReminders() else emptyList()
        val required = RequiredPercent.at(now, planned, reminderSettings, zone, profile.dayStartAt, slots)
        val text = formatter.format(
            template = strings.template(formatter.pickTemplate(reminderSettings.messages, progress, required)),
            name = profile.name.ifBlank { strings.defaultName },
            goal = profile.goal,
            consumed = consumed,
            remaining = HydrationMath.remaining(consumed, profile.goal),
            requiredPercent = required,
            unit = profile.volumeUnit,
        )
        val actions = QuickLogLabels.of(
            cups.observeActive().first().take(MAX_ACTIONS).map {
                val volume = volumeText(it.volume, profile.volumeUnit)
                val name = strings.cupName(it.name)
                QuickLogLabels.Cup(it.id, volume, name, strings.quickLogLabel(volume, name))
            },
        )
        poster.showReminder(
            ReminderContent(
                title = strings.reminderTitle,
                text = text,
                actions = actions,
                sticker = if (settings.get().notificationStickers) profile.characterId else null,
                sound = reminderSettings.sound,
                vibrate = reminderSettings.vibrate,
            ),
        )
        return decision
    }

    /** Posts "You reached X % today (Y of Z)" for [day] (default: the current app day). */
    suspend fun onSummary(day: LocalDate? = null) {
        if (!reminders.getSettings().summaryEnabled) return
        val profile = profiles.get()
        val summaryDay = day ?: DayWindow.dayOf(clock.now(), profile.dayStartAt, clock.zone())
        diagnostics.info(REMINDERS, "summary alarm received for $summaryDay")
        val consumed = logs.totalHydratedForDay(summaryDay)
        poster.showSummary(
            SummaryContent(
                percent = HydrationMath.percent(consumed, profile.goal).roundToInt(),
                consumed = volumeText(consumed, profile.volumeUnit),
                goal = volumeText(profile.goal, profile.volumeUnit),
            ),
        )
    }

    private fun volumeText(volume: Milliliters, unit: VolumeUnit) = VolumeFormatter.format(volume, unit)

    private companion object {
        const val MAX_ACTIONS = 3
    }
}

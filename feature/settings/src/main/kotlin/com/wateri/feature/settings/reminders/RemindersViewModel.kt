package com.wateri.feature.settings.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.model.reminder.AlarmClockMode
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.model.reminder.ReminderType
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The reminder editor. Every change is persisted through [ReminderRepository] and then re-arms the alarms
 * with [ReminderScheduler.rescheduleAll], so `dumpsys alarm` follows the screen immediately.
 */
@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val reminders: ReminderRepository,
    profiles: ProfileRepository,
    appSettings: SettingsRepository,
    private val scheduler: ReminderScheduler,
    private val clock: Clock,
) : ViewModel() {
    /** Serialises writes so quick toggles never interleave their reschedules. */
    private val writes = Mutex()

    val uiState: StateFlow<RemindersUiState> = combine(
        reminders.observeSettings(),
        reminders.observeStaticReminders(),
        profiles.observe(),
        appSettings.observe(),
    ) { settings, slots, profile, app ->
        val zone = clock.zone
        val day = DayWindow.dayOf(clock.instant(), profile.dayStartAt, zone)
        val sorted = slots.sortedBy { it.timeOfDay }
        RemindersUiState(
            loading = false,
            settings = settings,
            customReminders = sorted.filterNot { it.isDefault },
            defaultReminders = sorted.filter { it.isDefault },
            waterLevelPlan = ReminderPreview.waterLevel(settings, profile.goal, day, zone, profile.dayStartAt),
            intervalCount = ReminderPreview.intervalCount(settings, day, zone, profile.dayStartAt),
            goal = profile.goal,
            volumeUnit = profile.volumeUnit,
            name = profile.name,
            sticker = if (app.notificationStickers) profile.characterId else null,
            weekStart = app.weekStart,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), RemindersUiState())

    fun setEnabled(on: Boolean) = updateSettings { it.copy(isEnabled = on) }

    fun setType(type: ReminderType) = updateSettings { it.copy(type = type) }

    fun setStart(time: LocalTime) = updateSettings { it.copy(start = time) }

    fun setEnd(time: LocalTime) = updateSettings { it.copy(end = time) }

    fun setInterval(minutes: Int) {
        if (minutes in ReminderSettings.ALLOWED_INTERVAL_MINUTES) updateSettings { it.copy(intervalMinutes = minutes) }
    }

    fun toggleWeekDay(day: DayOfWeek) = updateSettings { settings ->
        val days = if (day in settings.weekDays) settings.weekDays - day else settings.weekDays + day
        settings.copy(weekDays = days)
    }

    /** A preset's days, already resolved against the locale's weekend; stored as an explicit set. */
    fun setWeekDays(days: Set<DayOfWeek>) = updateSettings { it.copy(weekDays = days) }

    fun setStopAtGoal(on: Boolean) = updateSettings { it.copy(stopAtGoal = on) }

    fun setSnoozeEnabled(on: Boolean) = updateSettings {
        it.copy(snoozeAfterLogMinutes = if (on) uiState.value.snoozeMinutes else null)
    }

    fun setSnoozeMinutes(minutes: Int) {
        if (minutes in SNOOZE_OPTIONS) updateSettings { it.copy(snoozeAfterLogMinutes = minutes) }
    }

    fun setSummary(on: Boolean) = updateSettings { it.copy(summaryEnabled = on) }

    /** The summary's own time; from now on it no longer follows the reminder window's end. */
    fun setSummaryTime(time: LocalTime) = updateSettings { it.copy(summaryTime = time) }

    fun toggleMessage(id: Long) = updateSettings { it.copy(messages = MessageDrafts.toggle(it.messages, id)) }

    fun addMessage(text: String) = updateSettings { it.copy(messages = MessageDrafts.add(it.messages, text)) }

    fun deleteMessage(id: Long) = updateSettings { it.copy(messages = MessageDrafts.delete(it.messages, id)) }

    /** When reminders are armed with `setAlarmClock`; re-armed at once like every other change. */
    fun setAlarmClockMode(mode: AlarmClockMode) = updateSettings { it.copy(alarmClockMode = mode) }

    /** null = the channel's default sound. */
    fun setSound(sound: ReminderSound) = updateSettings { it.copy(sound = sound) }

    fun setVibrate(vibrate: Boolean) = updateSettings { it.copy(vibrate = vibrate) }

    /** A custom STATIC slot; a time that already exists is switched on instead of duplicated. */
    fun addCustomReminder(time: LocalTime) = write {
        val existing = reminders.getStaticReminders().firstOrNull { it.timeOfDay == time }
        val slot =
            existing?.copy(isEnabled = true) ?: Reminder(id = 0, timeOfDay = time, isEnabled = true, isDefault = false)
        reminders.upsertStaticReminder(slot)
    }

    fun setReminderEnabled(reminder: Reminder, on: Boolean) = write {
        reminders.upsertStaticReminder(reminder.copy(isEnabled = on))
    }

    /** Only custom slots are deleted; default slots are toggled off instead. */
    fun deleteReminder(reminder: Reminder) = write {
        if (!reminder.isDefault) reminders.deleteStaticReminder(reminder.id)
    }

    /**
     * Re-arms every alarm without changing anything (Advanced › "Re-arm reminders now"). [onDone] runs once the
     * reschedule has finished: true on success, false when it failed (the failure is not rethrown).
     */
    fun rescheduleNow(onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = try {
                writes.withLock { scheduler.rescheduleAll() }
                true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            onDone(result)
        }
    }

    private fun updateSettings(transform: (ReminderSettings) -> ReminderSettings) = write {
        reminders.updateSettings(transform)
    }

    private fun write(block: suspend () -> Unit) {
        viewModelScope.launch {
            writes.withLock {
                block()
                scheduler.rescheduleAll()
            }
        }
    }

    companion object {
        /** "Skip reminders for N minutes after a log" choices, as in the original. */
        val SNOOZE_OPTIONS = listOf(15, 30, 45, 60, 90)
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

package com.wateri.feature.settings.reminders

import com.wateri.core.model.reminder.AlarmClockMode
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.model.reminder.ReminderType
import java.time.DayOfWeek
import java.time.LocalTime

/** Events of the reminder editor and its sub-screens; [from] binds them to a [RemindersViewModel]. */
internal data class ReminderActions(
    val onEnabled: (Boolean) -> Unit = {},
    val onType: (ReminderType) -> Unit = {},
    val onStart: (LocalTime) -> Unit = {},
    val onEnd: (LocalTime) -> Unit = {},
    val onInterval: (Int) -> Unit = {},
    val onWeekDay: (DayOfWeek) -> Unit = {},
    val onWeekDays: (Set<DayOfWeek>) -> Unit = {},
    val onStopAtGoal: (Boolean) -> Unit = {},
    val onSnoozeEnabled: (Boolean) -> Unit = {},
    val onSnoozeMinutes: (Int) -> Unit = {},
    val onSummary: (Boolean) -> Unit = {},
    val onSummaryTime: (LocalTime) -> Unit = {},
    val onAlarmClockMode: (AlarmClockMode) -> Unit = {},
    val onToggleMessage: (Long) -> Unit = {},
    val onAddMessage: (String) -> Unit = {},
    val onDeleteMessage: (Long) -> Unit = {},
    val onSound: (ReminderSound) -> Unit = {},
    val onVibrate: (Boolean) -> Unit = {},
    val onAddReminder: (LocalTime) -> Unit = {},
    val onReminderEnabled: (Reminder, Boolean) -> Unit = { _, _ -> },
    val onDeleteReminder: (Reminder) -> Unit = {},
) {
    companion object {
        fun from(vm: RemindersViewModel) = ReminderActions(
            onEnabled = vm::setEnabled,
            onType = vm::setType,
            onStart = vm::setStart,
            onEnd = vm::setEnd,
            onInterval = vm::setInterval,
            onWeekDay = vm::toggleWeekDay,
            onWeekDays = vm::setWeekDays,
            onStopAtGoal = vm::setStopAtGoal,
            onSnoozeEnabled = vm::setSnoozeEnabled,
            onSnoozeMinutes = vm::setSnoozeMinutes,
            onSummary = vm::setSummary,
            onSummaryTime = vm::setSummaryTime,
            onAlarmClockMode = vm::setAlarmClockMode,
            onToggleMessage = vm::toggleMessage,
            onAddMessage = vm::addMessage,
            onDeleteMessage = vm::deleteMessage,
            onSound = vm::setSound,
            onVibrate = vm::setVibrate,
            onAddReminder = vm::addCustomReminder,
            onReminderEnabled = vm::setReminderEnabled,
            onDeleteReminder = vm::deleteReminder,
        )
    }
}

package com.wateri.core.notifications.health

import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.domain.reminder.ReminderHealth
import com.wateri.core.notifications.alarm.AlarmReminderScheduler
import com.wateri.core.notifications.diagnostics.REMINDERS
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Live [ReminderHealth] for UI banners, refreshed whenever the app comes to the foreground and when the exact-alarm
 * grant changes ([ReminderHealthInitializer] wires both). Each refresh also re-arms the alarms if the exact-alarm
 * grant changed since they were last armed (phone report D2: the grant was reset on boot and the system broadcast
 * never arrived).
 */
@Singleton
class ReminderHealthMonitor @Inject internal constructor(
    private val probe: ReminderHealthProbe,
    private val scheduler: AlarmReminderScheduler,
    private val diagnostics: DiagnosticsLog,
    dispatchers: DispatcherProvider,
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val state = MutableStateFlow(ReminderHealth())
    private var logged: ReminderHealth? = null

    /** Starts healthy (no banner flash) and updates on the first [refresh]. */
    val health: StateFlow<ReminderHealth> = state.asStateFlow()

    /** Fire-and-forget [check]; safe from the main thread. */
    fun refresh() {
        scope.launch { runCatching { check() }.onFailure { diagnostics.warn(REMINDERS, "health check failed", it) } }
    }

    /** Reads the current health, publishes it and re-arms alarms if the exact-alarm grant changed. */
    suspend fun check(): ReminderHealth {
        val current = probe.current()
        state.value = current
        if (current != logged) {
            logged = current
            diagnostics.info(
                REMINDERS,
                "health: exactAlarms=${current.exactAlarmsAllowed} " +
                    "batteryOptimisationIgnored=${current.batteryOptimisationIgnored} " +
                    "notifications=${current.notificationsEnabled}",
            )
        }
        scheduler.rescheduleIfPermissionChanged()
        return current
    }
}

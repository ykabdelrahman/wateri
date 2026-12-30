package com.wateri.feature.home.banner

import com.wateri.core.domain.reminder.ReminderHealth
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.notifications.health.ReminderHealthMonitor
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Live reminder health for the banner; backed by `ReminderHealthMonitor`, faked in tests. */
interface ReminderHealthSource {
    val health: Flow<ReminderHealth>
    val remindersEnabled: Flow<Boolean>

    /** Re-reads the health now (e.g. after a translucent system dialog, which doesn't stop the process). */
    fun refresh()
}

internal class MonitorReminderHealthSource @Inject constructor(
    private val monitor: ReminderHealthMonitor,
    reminders: ReminderRepository,
) : ReminderHealthSource {
    override val health: Flow<ReminderHealth> = monitor.health
    override val remindersEnabled = reminders.observeSettings().map { it.isEnabled }.distinctUntilChanged()

    override fun refresh() = monitor.refresh()
}

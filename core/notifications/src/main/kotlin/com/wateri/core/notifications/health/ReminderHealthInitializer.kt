package com.wateri.core.notifications.health

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleInitializer
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.startup.Initializer
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.notifications.diagnostics.REMINDERS
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * Started by androidx.startup with the process (declared in this module's manifest, so `:app` needs no code).
 * Refreshes [ReminderHealthMonitor] on every foreground and listens for the exact-alarm state change at runtime,
 * besides the manifest receiver, because some ROMs never deliver it to the manifest receiver.
 * The monitor is looked up lazily: initializers run before `Application.onCreate`, when Hilt is not ready yet.
 */
class ReminderHealthInitializer : Initializer<Unit> {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface MonitorEntryPoint {
        fun reminderHealthMonitor(): ReminderHealthMonitor

        fun diagnosticsLog(): DiagnosticsLog
    }

    override fun create(context: Context) {
        val app = context.applicationContext
        val entryPoint by lazy { EntryPointAccessors.fromApplication(app, MonitorEntryPoint::class.java) }
        val monitor by lazy { entryPoint.reminderHealthMonitor() }
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) = monitor.refresh()
            },
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    entryPoint.diagnosticsLog().info(REMINDERS, "exact-alarm permission broadcast (runtime receiver)")
                    monitor.refresh()
                }
            }
            // System broadcasts still reach a not-exported runtime receiver.
            ContextCompat.registerReceiver(
                app,
                receiver,
                IntentFilter(EXACT_ALARM_STATE_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = listOf(ProcessLifecycleInitializer::class.java)

    private companion object {
        /** `AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED` (API 31). */
        const val EXACT_ALARM_STATE_CHANGED = "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
    }
}

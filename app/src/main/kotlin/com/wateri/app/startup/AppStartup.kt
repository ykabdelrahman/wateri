package com.wateri.app.startup

import android.app.ActivityManager
import com.wateri.app.shortcuts.AppShortcuts
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.designsystem.visual.prewarmCompanion
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.usecase.RecordFirstUseUseCase
import com.wateri.feature.widgets.update.WidgetSync
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Work that must happen every time the process starts: record first use (for anniversaries), make sure the
 * reminder alarms are armed, and keep home-screen widgets and launcher shortcuts in step with the data. Runs off
 * the main thread (the dependencies are [Lazy] so they are built there too) and never throws into the Application.
 *
 * The alarms are always armed at once. Widgets and shortcuts render pictures, so when the user is opening the app
 * they wait until the first screen is up; a process started for a reminder or a widget tap does not wait.
 */
@Singleton
class AppStartup @Inject constructor(
    private val recordFirstUse: Lazy<RecordFirstUseUseCase>,
    private val scheduler: Lazy<ReminderScheduler>,
    private val widgetSync: Lazy<WidgetSync>,
    private val shortcuts: Lazy<AppShortcuts>,
    private val profiles: Lazy<ProfileRepository>,
    private val diagnostics: DiagnosticsLog,
    private val dispatchers: DispatcherProvider,
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val contentReady = CompletableDeferred<Unit>()

    fun launch(openedByUser: Boolean = isOpenedByUser()) {
        diagnostics.info(TAG, "process start")
        if (openedByUser) {
            // Decode the companion Home is about to draw while the main thread is still starting the activity.
            scope.launch(dispatchers.default) {
                runCatching { prewarmCompanion(profiles.get().get().characterId) }
                    .onFailure { diagnostics.warn(TAG, "prewarm failed", it) }
            }
        }
        scope.launch {
            runCatching { recordFirstUse.get()() }.onFailure { diagnostics.warn(TAG, "recordFirstUse failed", it) }
            runCatching { scheduler.get().rescheduleAll() }
                .onFailure { diagnostics.warn(TAG, "rescheduleAll failed", it) }
        }
        scope.launch {
            if (openedByUser) {
                withTimeoutOrNull(MAX_WAIT_MS) { contentReady.await() }
                delay(SETTLE_MS)
            }
            runCatching { widgetSync.get().start() }.onFailure { diagnostics.warn(TAG, "widget sync failed", it) }
            runCatching { shortcuts.get().start() }.onFailure { diagnostics.warn(TAG, "shortcuts failed", it) }
        }
    }

    /** The first screen is complete: the deferred work may begin. */
    fun onContentReady() {
        contentReady.complete(Unit)
    }

    private companion object {
        const val TAG = "Startup"
        const val MAX_WAIT_MS = 5_000L

        /** Leaves the first frames and their entrance animations alone. */
        const val SETTLE_MS = 1_000L

        /** A process created for an activity starts in the foreground; one for a receiver or worker does not. */
        fun isOpenedByUser(): Boolean {
            val state = ActivityManager.RunningAppProcessInfo().also(ActivityManager::getMyMemoryState)
            return state.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
        }
    }
}

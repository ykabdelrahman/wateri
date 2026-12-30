package com.wateri.core.notifications.receiver

import android.content.BroadcastReceiver
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.notifications.diagnostics.REMINDERS
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

/** Receivers get ~10 s after `goAsync()`; stay well inside it. */
private const val ASYNC_TIMEOUT_MS = 8_000L

/**
 * Runs [block] off the main thread while keeping the broadcast alive (`goAsync`). Failures are logged instead of
 * crashing the process: a missed reminder is better than a crash loop on every alarm.
 */
internal fun BroadcastReceiver.launchAsync(diagnostics: DiagnosticsLog, name: String, block: suspend () -> Unit) {
    val pending = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        try {
            withTimeout(ASYNC_TIMEOUT_MS) { block() }
        } catch (e: CancellationException) {
            diagnostics.warn(REMINDERS, "$name timed out", e)
        } catch (
            @Suppress("TooGenericExceptionCaught") e: Exception,
        ) {
            diagnostics.error(REMINDERS, "$name failed", e)
        } finally {
            pending.finish()
        }
    }
}

package com.wateri.core.notifications

import com.wateri.core.common.diagnostics.DiagnosticsLog
import java.util.concurrent.CopyOnWriteArrayList

/** Keeps every diagnostics entry as "L/tag: message" so tests can read what would reach the shared log. */
class RecordingDiagnostics : DiagnosticsLog {
    val lines = CopyOnWriteArrayList<String>()

    override fun log(level: DiagnosticsLog.Level, tag: String, message: String, throwable: Throwable?) {
        lines += "${level.letter}/$tag: $message" + (throwable?.let { " ${it.stackTraceToString()}" } ?: "")
    }

    val text: String get() = lines.joinToString("\n")
}

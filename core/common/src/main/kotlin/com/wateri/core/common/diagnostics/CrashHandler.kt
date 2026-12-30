package com.wateri.core.common.diagnostics

/** Records an uncaught exception synchronously (the process is about to die). */
fun interface CrashRecorder {
    fun recordCrash(threadName: String, throwable: Throwable)
}

/**
 * Writes the crash to the diagnostics log, then always hands it to the [previous] handler so Android still shows
 * the crash and reports it to Play Console Android Vitals.
 */
class DiagnosticsCrashHandler(
    private val recorder: CrashRecorder,
    private val previous: Thread.UncaughtExceptionHandler?,
) : Thread.UncaughtExceptionHandler {
    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        try {
            recorder.recordCrash(thread.name, throwable)
        } catch (
            @Suppress("TooGenericExceptionCaught", "SwallowedException") _: Throwable,
        ) {
            // Never let diagnostics hide the real crash.
        } finally {
            previous?.uncaughtException(thread, throwable)
        }
    }

    companion object {
        /** Chains in front of the current default handler. Call once, from `Application.onCreate`. */
        fun install(recorder: CrashRecorder) {
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            if (previous is DiagnosticsCrashHandler) return
            Thread.setDefaultUncaughtExceptionHandler(DiagnosticsCrashHandler(recorder, previous))
        }
    }
}

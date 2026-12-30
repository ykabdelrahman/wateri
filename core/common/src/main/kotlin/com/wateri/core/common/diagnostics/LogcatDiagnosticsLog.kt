package com.wateri.core.common.diagnostics

import android.util.Log

/** Debug builds mirror every diagnostics entry to Logcat: `adb logcat -s Wateri`. */
internal object LogcatDiagnosticsLog : DiagnosticsLog {
    private const val TAG = "Wateri"

    override fun log(level: DiagnosticsLog.Level, tag: String, message: String, throwable: Throwable?) {
        val line = "[$tag] $message"
        when (level) {
            DiagnosticsLog.Level.INFO -> Log.i(TAG, line, throwable)
            DiagnosticsLog.Level.WARN -> Log.w(TAG, line, throwable)
            DiagnosticsLog.Level.ERROR -> Log.e(TAG, line, throwable)
        }
    }
}

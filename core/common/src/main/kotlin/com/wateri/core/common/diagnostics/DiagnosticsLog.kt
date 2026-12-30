package com.wateri.core.common.diagnostics

/**
 * Local, user-shareable trace of what the app decided (reminder scheduling, alarm delivery, permission state) and
 * of crashes. Nothing is ever sent anywhere; see `docs/DIAGNOSTICS.md`.
 *
 * Privacy rule for callers: log ids, times, enum reasons and on/off states only. Never drink amounts, goals,
 * profile fields or notification text.
 */
interface DiagnosticsLog {
    fun log(level: Level, tag: String, message: String, throwable: Throwable? = null)

    fun info(tag: String, message: String, throwable: Throwable? = null) = log(Level.INFO, tag, message, throwable)

    fun warn(tag: String, message: String, throwable: Throwable? = null) = log(Level.WARN, tag, message, throwable)

    fun error(tag: String, message: String, throwable: Throwable? = null) = log(Level.ERROR, tag, message, throwable)

    enum class Level(val letter: Char) {
        INFO('I'),
        WARN('W'),
        ERROR('E'),
    }

    companion object {
        /** Discards everything; for tests and previews. */
        val NONE: DiagnosticsLog = object : DiagnosticsLog {
            override fun log(level: Level, tag: String, message: String, throwable: Throwable?) = Unit
        }
    }
}

/** What Settings › About › Diagnostics shows and shares. Blocking: call off the main thread. */
interface DiagnosticsFiles {
    /** Bytes on disk across the rotated log files. */
    fun sizeBytes(): Long

    /** When the last uncaught exception was recorded, or null. */
    fun lastCrashAt(): java.time.Instant?

    /** A device/app header followed by the log, oldest line first. */
    fun exportText(): String

    fun clear()
}

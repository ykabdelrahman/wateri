package com.wateri.core.common.diagnostics

import com.wateri.core.common.time.AppClock
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.concurrent.ExecutorService
import java.util.concurrent.TimeUnit

/**
 * [DiagnosticsLog] over a [RotatingLogFile] in [dir] (`filesDir/diagnostics`). Entries are formatted on the
 * caller's thread and written on [writer] (a single background thread), so logging never blocks the main thread;
 * a crash is written and waited for. [mirror] receives every entry too (Logcat in debug builds).
 */
class FileDiagnosticsLog(
    private val dir: File,
    private val clock: AppClock,
    private val writer: ExecutorService,
    private val header: () -> String,
    private val mirror: DiagnosticsLog = DiagnosticsLog.NONE,
    maxBytesPerFile: Long = MAX_BYTES_PER_FILE,
) : DiagnosticsLog,
    DiagnosticsFiles,
    CrashRecorder {
    private val file = RotatingLogFile(dir, maxBytesPerFile)
    private val lock = Any()
    private val crashMarker get() = File(dir, LAST_CRASH)

    override fun log(level: DiagnosticsLog.Level, tag: String, message: String, throwable: Throwable?) {
        mirror.log(level, tag, message, throwable)
        val entry = format(level, tag, message, throwable)
        runCatching { writer.execute { write(entry) } }
    }

    override fun recordCrash(threadName: String, throwable: Throwable) {
        val now = clock.now()
        val entry = format(
            DiagnosticsLog.Level.ERROR,
            CRASH_TAG,
            "uncaught exception on thread $threadName; ${header()}",
            throwable,
        )
        val task = writer.submit {
            write(entry)
            synchronized(lock) { crashMarker.writeText(now.toEpochMilli().toString()) }
        }
        task.get(CRASH_WRITE_TIMEOUT_MS, TimeUnit.MILLISECONDS)
    }

    override fun sizeBytes(): Long = synchronized(lock) { file.sizeBytes() }

    override fun lastCrashAt(): Instant? = synchronized(lock) {
        crashMarker.takeIf { it.exists() }?.readText()?.trim()?.toLongOrNull()?.let(Instant::ofEpochMilli)
    }

    override fun exportText(): String = synchronized(lock) {
        val zoned = clock.now().atZone(clock.zone()).truncatedTo(ChronoUnit.SECONDS)
        val crash = lastCrashAt()?.atZone(clock.zone())?.truncatedTo(ChronoUnit.SECONDS)
        buildString {
            appendLine("Wateri diagnostics, exported ${zoned.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)}")
            appendLine(header())
            appendLine("Last crash: ${crash?.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME) ?: "none"}")
            appendLine("----")
            append(file.readAll())
        }
    }

    override fun clear() = synchronized(lock) {
        file.clear()
        crashMarker.delete()
        Unit
    }

    private fun write(entry: String) = synchronized(lock) { runCatching { file.append(entry) } }

    private fun format(level: DiagnosticsLog.Level, tag: String, message: String, throwable: Throwable?): String {
        val time = clock.now().atZone(clock.zone()).truncatedTo(ChronoUnit.MILLIS)
        return buildString {
            append(time.format(ENTRY_TIME)).append(' ')
            append(level.letter).append('/').append(tag).append(": ").append(message).append('\n')
            if (throwable != null) append(stackTrace(throwable))
        }
    }

    private fun stackTrace(throwable: Throwable): String {
        val out = StringWriter()
        PrintWriter(out).use { throwable.printStackTrace(it) }
        return out.toString()
    }

    companion object {
        /** Two files of this size: at most ~256 KB on disk. */
        const val MAX_BYTES_PER_FILE = 128L * 1024
        const val CRASH_TAG = "Crash"
        const val LAST_CRASH = "last_crash"
        private const val CRASH_WRITE_TIMEOUT_MS = 1_500L

        /** ISO-8601 with the millis always three digits, so the lines stay aligned (ISO_OFFSET drops zeros). */
        private val ENTRY_TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSXXX")
    }
}

package com.wateri.core.common.diagnostics

import com.google.common.truth.Truth.assertThat
import com.wateri.core.common.time.AppClock
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.concurrent.Executors
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileDiagnosticsLogTest {
    @get:Rule val temp = TemporaryFolder()

    private val clock = object : AppClock {
        var now: Instant = Instant.parse("2026-10-24T08:00:00Z")

        override fun now() = now

        override fun zone(): ZoneId = ZoneOffset.ofHours(2)
    }
    private val writer = Executors.newSingleThreadExecutor()
    private val dir by lazy { temp.newFolder("diagnostics") }

    private fun log(maxBytes: Long = FileDiagnosticsLog.MAX_BYTES_PER_FILE) =
        FileDiagnosticsLog(dir, clock, writer, header = { "Wateri 1.0.0 (1); Test Phone" }, maxBytesPerFile = maxBytes)

    /** Waits for queued writes. */
    private fun flush() = writer.submit {}.get()

    @After
    fun tearDown() = writer.shutdownNow().let { }

    @Test
    fun `writes timestamped lines with level and tag off the caller thread`() {
        val log = log()
        log.info("Reminders", "scheduled 2 reminders")
        log.warn("Reminders", "exact alarm refused", IllegalStateException("boom"))
        flush()
        val text = File(dir, RotatingLogFile.CURRENT).readText()
        assertThat(text).contains("2026-10-24T10:00:00.000+02:00 I/Reminders: scheduled 2 reminders\n")
        assertThat(text).contains("W/Reminders: exact alarm refused\njava.lang.IllegalStateException: boom")
    }

    @Test
    fun `millis are always three digits so the lines line up`() {
        val log = log()
        clock.now = Instant.parse("2026-10-24T08:00:00.080Z")
        log.info("Reminders", "quick log")
        clock.now = Instant.parse("2026-10-24T08:00:01.710Z")
        log.info("Reminders", "quick log")
        flush()
        val text = File(dir, RotatingLogFile.CURRENT).readText()
        assertThat(text).contains("2026-10-24T10:00:00.080+02:00 I/Reminders")
        assertThat(text).contains("2026-10-24T10:00:01.710+02:00 I/Reminders")
    }

    @Test
    fun `rotation keeps at most two files under the limit and drops the oldest lines`() {
        val log = log(maxBytes = 1_024)
        repeat(200) { log.info("T", "line %03d padded to make it longer".format(it)) }
        flush()
        assertThat(dir.list()!!.toList()).containsExactly(RotatingLogFile.CURRENT, RotatingLogFile.PREVIOUS)
        dir.listFiles()!!.forEach { assertThat(it.length()).isAtMost(1_024L) }
        assertThat(log.sizeBytes()).isAtMost(2_048L)
        val export = log.exportText()
        assertThat(export).contains("line 199")
        assertThat(export).doesNotContain("line 000")
        assertThat(export.indexOf("line 198")).isLessThan(export.indexOf("line 199"))
    }

    @Test
    fun `an entry bigger than the limit is cut instead of breaking the bound`() {
        val log = log(maxBytes = 512)
        log.error("T", "x".repeat(5_000))
        flush()
        assertThat(log.sizeBytes()).isAtMost(512L)
    }

    @Test
    fun `a crash is written synchronously with the device header and remembered`() {
        val log = log()
        log.recordCrash("main", IllegalArgumentException("bad state"))
        assertThat(log.lastCrashAt()).isEqualTo(clock.now)
        val export = log.exportText()
        assertThat(export).contains("Last crash: 2026-10-24T10:00:00+02:00")
        assertThat(export).contains("E/Crash: uncaught exception on thread main; Wateri 1.0.0 (1); Test Phone")
        assertThat(export).contains("java.lang.IllegalArgumentException: bad state")
    }

    @Test
    fun `clear removes the log and the crash marker`() {
        val log = log()
        log.info("T", "hello")
        log.recordCrash("main", RuntimeException())
        log.clear()
        assertThat(log.sizeBytes()).isEqualTo(0L)
        assertThat(log.lastCrashAt()).isNull()
        assertThat(log.exportText()).contains("Last crash: none")
    }

    @Test
    fun `entries are mirrored`() {
        val mirrored = mutableListOf<String>()
        val mirror = object : DiagnosticsLog {
            override fun log(level: DiagnosticsLog.Level, tag: String, message: String, throwable: Throwable?) {
                mirrored += "$tag $message"
            }
        }
        FileDiagnosticsLog(dir, clock, writer, header = { "" }, mirror = mirror).info("Startup", "process start")
        assertThat(mirrored).containsExactly("Startup process start")
    }
}

package com.wateri.core.common.diagnostics

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DiagnosticsCrashHandlerTest {
    private val delegated = mutableListOf<Throwable>()
    private val previous = Thread.UncaughtExceptionHandler { _, e -> delegated += e }

    @Test
    fun `records the crash, then delegates to the previous handler`() {
        val recorded = mutableListOf<String>()
        val crash = IllegalStateException("boom")
        DiagnosticsCrashHandler({ thread, e -> recorded += "$thread ${e.message}" }, previous)
            .uncaughtException(Thread.currentThread(), crash)
        assertThat(recorded).containsExactly("${Thread.currentThread().name} boom")
        assertThat(delegated).containsExactly(crash)
    }

    @Test
    fun `still delegates when recording fails`() {
        val crash = IllegalStateException("boom")
        DiagnosticsCrashHandler({ _, _ -> error("disk full") }, previous)
            .uncaughtException(Thread.currentThread(), crash)
        assertThat(delegated).containsExactly(crash)
    }

    @Test
    fun `install chains in front of the current default handler once`() {
        val original = Thread.getDefaultUncaughtExceptionHandler()
        try {
            Thread.setDefaultUncaughtExceptionHandler(previous)
            val recorder = CrashRecorder { _, _ -> }
            DiagnosticsCrashHandler.install(recorder)
            DiagnosticsCrashHandler.install(recorder)
            val installed = Thread.getDefaultUncaughtExceptionHandler()
            assertThat(installed).isInstanceOf(DiagnosticsCrashHandler::class.java)
            val crash = RuntimeException()
            installed!!.uncaughtException(Thread.currentThread(), crash)
            assertThat(delegated).containsExactly(crash)
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(original)
        }
    }
}

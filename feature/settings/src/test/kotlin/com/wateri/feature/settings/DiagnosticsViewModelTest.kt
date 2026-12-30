package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.common.diagnostics.DiagnosticsFiles
import com.wateri.feature.settings.diagnostics.DiagnosticsViewModel
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiagnosticsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val clock = Clock.fixed(Instant.parse("2026-10-24T12:00:00Z"), ZoneOffset.UTC)
    private val documents = FakeDocuments()
    private val files = object : DiagnosticsFiles {
        var text = "line\n"
        var crash: Instant? = Instant.parse("2026-10-23T08:00:00Z")

        override fun sizeBytes() = text.length.toLong()

        override fun lastCrashAt() = crash

        override fun exportText() = "header\n$text"

        override fun clear() {
            text = ""
            crash = null
        }
    }

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = DiagnosticsViewModel(
        files,
        documents,
        object : DispatcherProvider {
            override val main = dispatcher
            override val io = dispatcher
            override val default = dispatcher
        },
        clock,
    )

    @Test
    fun `shows size and last crash, shares the export as a dated text file`() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()
        assertThat(vm.uiState.value.sizeBytes).isEqualTo(5L)
        assertThat(vm.uiState.value.lastCrashAt).isEqualTo(files.crash)

        vm.share()
        advanceUntilIdle()
        assertThat(vm.uiState.value.shareUri).isEqualTo("content://share/wateri-diagnostics-2026-10-24.txt")
        assertThat(documents.files["share/wateri-diagnostics-2026-10-24.txt"]).isEqualTo("header\nline\n")
        vm.onShareHandled()
        assertThat(vm.uiState.value.shareUri).isNull()
    }

    @Test
    fun `clear empties the log and forgets the crash`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.clear()
        advanceUntilIdle()
        assertThat(vm.uiState.value.sizeBytes).isEqualTo(0L)
        assertThat(vm.uiState.value.lastCrashAt).isNull()
    }

    @Test
    fun `clear also deletes the shared copy but keeps other exports`() = runTest(dispatcher) {
        documents.files["share/wateri-backup.json"] = "{}"
        val vm = viewModel()
        vm.share()
        advanceUntilIdle()
        assertThat(documents.files).containsKey("share/wateri-diagnostics-2026-10-24.txt")

        vm.clear()
        advanceUntilIdle()
        assertThat(documents.files.keys).containsExactly("share/wateri-backup.json")
    }
}

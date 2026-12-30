package com.wateri.app.startup

import com.wateri.app.shortcuts.AppShortcuts
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.common.diagnostics.DiagnosticsLog
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.usecase.RecordFirstUseUseCase
import com.wateri.feature.widgets.update.WidgetSync
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppStartupTest {
    private val dispatcher = StandardTestDispatcher()
    private val firstUse = mockk<RecordFirstUseUseCase> { coEvery { this@mockk.invoke() } returns Instant.EPOCH }
    private val scheduler = mockk<ReminderScheduler>(relaxUnitFun = true)
    private val widgets = mockk<WidgetSync>(relaxUnitFun = true)
    private val shortcuts = mockk<AppShortcuts>(relaxUnitFun = true)

    // Only the companion's ID is read from it; drawing needs a device, and a failure there must not matter.
    private val profiles = mockk<ProfileRepository> { coEvery { get() } throws IllegalStateException("no profile") }
    private val startup = AppStartup(
        { firstUse },
        { scheduler },
        { widgets },
        { shortcuts },
        { profiles },
        DiagnosticsLog.NONE,
        object : DispatcherProvider {
            override val main = dispatcher
            override val io = dispatcher
            override val default = dispatcher
        },
    )

    private fun verifySynced(times: Int) {
        verify(exactly = times) { widgets.start() }
        verify(exactly = times) { shortcuts.start() }
    }

    @Test
    fun `opening the app arms the alarms at once and leaves widgets until the first screen is up`() =
        runTest(dispatcher) {
            startup.launch(openedByUser = true)
            runCurrent()
            coVerify(exactly = 1) { scheduler.rescheduleAll() }
            verifySynced(0)

            startup.onContentReady()
            advanceTimeBy(1_001)
            verifySynced(1)
        }

    @Test
    fun `widgets start even if the first screen never reports`() = runTest(dispatcher) {
        startup.launch(openedByUser = true)
        advanceUntilIdle()
        verifySynced(1)
    }

    @Test
    fun `a process started in the background syncs everything at once`() = runTest(dispatcher) {
        startup.launch(openedByUser = false)
        runCurrent()
        coVerify(exactly = 1) { scheduler.rescheduleAll() }
        verifySynced(1)
    }
}

package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.usecase.BackupUseCase
import com.wateri.core.domain.usecase.EvaluateAchievementsUseCase
import com.wateri.core.domain.usecase.ExportCsvUseCase
import com.wateri.core.domain.usecase.ImportCsvUseCase
import com.wateri.core.domain.usecase.ResetDataUseCase
import com.wateri.core.domain.usecase.RestoreUseCase
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.settings.data.DataMessage
import com.wateri.feature.settings.data.DataViewModel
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
class DataViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val clock = Clock.fixed(Instant.parse("2026-10-21T12:00:00Z"), ZoneOffset.UTC)
    private val logs = FakeDrinkLogRepository()
    private val types = FakeDrinkTypeRepository(DrinkCatalog.all)
    private val profiles = FakeProfileRepository()
    private val settings = FakeSettingsRepository()
    private val reminders = FakeReminderRepository()
    private val cups = FakeCupRepository(DefaultCups.all)
    private val achievements = FakeAchievementRepository()
    private val scheduler = FakeReminderScheduler()
    private val codec = FakeBackupCodec()
    private val documents = FakeDocuments()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(): DataViewModel {
        val evaluate = EvaluateAchievementsUseCase(logs, profiles, cups, settings, achievements, clock)
        return DataViewModel(
            ExportCsvUseCase(logs, types, clock),
            ImportCsvUseCase(logs, types, evaluate, scheduler, clock),
            BackupUseCase(profiles, settings, reminders, cups, types, logs, achievements, codec, clock),
            RestoreUseCase(
                profiles,
                settings,
                reminders,
                cups,
                types,
                logs,
                achievements,
                codec,
                scheduler,
                DirectTransactionRunner(),
            ),
            ResetDataUseCase(logs, achievements, scheduler),
            documents,
            clock,
        )
    }

    private suspend fun logWater(ml: Double) = logs.insert(
        DrinkLog(
            0, Instant.parse("2026-10-21T08:30:00Z"), Milliliters(ml), Milliliters(ml), DrinkCatalog.WATER_ID,
            "Water", "small_water", "#3498db", HydrationFactor.WATER, DrinkLogSource.APP,
        ),
    )

    @Test
    fun `file names carry the date`() {
        val vm = viewModel()
        assertThat(vm.csvFileName).isEqualTo("wateri-history-2026-10-21.csv")
        assertThat(vm.backupFileName).isEqualTo("wateri-backup-2026-10-21.json")
    }

    @Test
    fun `export then import round-trips the history`() = runTest(dispatcher) {
        logWater(250.0)
        val vm = viewModel()
        vm.exportCsvTo("content://out.csv")
        advanceUntilIdle()
        assertThat(vm.uiState.value.message).isEqualTo(DataMessage.Exported)
        assertThat(documents.files.getValue("content://out.csv")).contains("Water")

        logs.deleteAll()
        vm.importCsvFrom("content://out.csv")
        advanceUntilIdle()
        assertThat(vm.uiState.value.message).isEqualTo(DataMessage.Imported(count = 1, skipped = 0))
        assertThat(logs.rows.value.single().volume.value).isEqualTo(250.0)

        vm.importCsvFrom("content://out.csv")
        advanceUntilIdle()
        assertThat(vm.uiState.value.message).isEqualTo(DataMessage.Imported(count = 0, skipped = 0, duplicates = 1))
        assertThat(logs.rows.value).hasSize(1)
    }

    @Test
    fun `restore waits for confirmation and rejects a non-backup file`() = runTest(dispatcher) {
        documents.files["content://bad.json"] = "hello"
        val vm = viewModel()
        vm.onRestorePicked("content://bad.json")
        assertThat(vm.uiState.value.pendingRestoreUri).isEqualTo("content://bad.json")

        vm.confirmRestore()
        advanceUntilIdle()
        assertThat(vm.uiState.value.pendingRestoreUri).isNull()
        assertThat(vm.uiState.value.message).isEqualTo(DataMessage.RestoreInvalid)
        assertThat(scheduler.rescheduleCount).isEqualTo(0)
    }

    @Test
    fun `backup then restore replaces the history and re-arms reminders`() = runTest(dispatcher) {
        logWater(500.0)
        val vm = viewModel()
        vm.backupTo("content://b.json")
        advanceUntilIdle()
        logs.deleteAll()

        vm.onRestorePicked("content://b.json")
        vm.confirmRestore()
        advanceUntilIdle()
        assertThat(vm.uiState.value.message).isEqualTo(DataMessage.Restored)
        assertThat(logs.rows.value).hasSize(1)
        assertThat(scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `a failing file reports instead of crashing`() = runTest(dispatcher) {
        documents.failing = true
        val vm = viewModel()
        vm.exportCsvTo("content://x")
        advanceUntilIdle()
        assertThat(vm.uiState.value.message).isEqualTo(DataMessage.FileFailed)
        assertThat(vm.uiState.value.busy).isFalse()
    }

    @Test
    fun `a restore that fails while writing reports it instead of crashing`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.backupTo("content://b.json")
        advanceUntilIdle()
        achievements.failUpserts = true

        vm.onRestorePicked("content://b.json")
        vm.confirmRestore()
        advanceUntilIdle()
        assertThat(vm.uiState.value.message).isEqualTo(DataMessage.RestoreFailed)
        assertThat(vm.uiState.value.busy).isFalse()
        assertThat(scheduler.rescheduleCount).isEqualTo(0)
    }

    @Test
    fun `an unexpected error in any action is reported`() = runTest(dispatcher) {
        achievements.failUpserts = true
        logWater(250.0)
        val vm = viewModel()
        vm.reset()
        advanceUntilIdle()
        assertThat(vm.uiState.value.message).isEqualTo(DataMessage.Failed)
        assertThat(vm.uiState.value.busy).isFalse()
    }

    @Test
    fun `share prepares a content uri, reset clears history`() = runTest(dispatcher) {
        logWater(250.0)
        val vm = viewModel()
        vm.shareCsv()
        advanceUntilIdle()
        assertThat(vm.uiState.value.shareUri).isEqualTo("content://share/wateri-history-2026-10-21.csv")
        vm.onShareHandled()

        vm.reset()
        advanceUntilIdle()
        assertThat(logs.rows.value).isEmpty()
        assertThat(vm.uiState.value.message).isEqualTo(DataMessage.ResetDone)
    }
}

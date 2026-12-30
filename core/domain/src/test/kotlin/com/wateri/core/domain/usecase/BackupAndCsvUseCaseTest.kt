package com.wateri.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.backup.BackupFormatException
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.testing.UseCaseFixture
import com.wateri.core.domain.testing.cup
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.reminder.Reminder
import com.wateri.core.model.unit.ml
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupAndCsvUseCaseTest {
    private val f = UseCaseFixture()
    private val backup = BackupUseCase(
        f.profiles,
        f.settings,
        f.reminders,
        f.cups,
        f.drinkTypes,
        f.logs,
        f.achievements,
        f.codec,
        f.clock,
    )
    private val restore = RestoreUseCase(
        f.profiles,
        f.settings,
        f.reminders,
        f.cups,
        f.drinkTypes,
        f.logs,
        f.achievements,
        f.codec,
        f.scheduler,
        f.transactions,
    )

    @Test
    fun `restore brings back the backed up state`() = runTest {
        f.logs.insert(drinkLog(volume = 400.0))
        f.reminders.upsertStaticReminder(Reminder(0, LocalTime.of(8, 0), isEnabled = true, isDefault = true))
        f.profiles.update { it.copy(name = "Before") }
        val token = backup()

        f.logs.insert(drinkLog(volume = 999.0))
        f.cups.upsert(cup(id = 0, name = "Mug"))
        f.reminders.upsertStaticReminder(Reminder(0, LocalTime.of(22, 0), isEnabled = true, isDefault = false))
        f.profiles.update { it.copy(name = "After") }

        val snapshot = restore(token)
        assertThat(snapshot.logs).hasSize(1)
        assertThat(f.logs.rows.value.map { it.volume }).containsExactly(400.ml)
        assertThat(f.profiles.state.value.name).isEqualTo("Before")
        assertThat(f.cups.getActive().map { it.name }).doesNotContain("Mug")
        assertThat(f.reminders.statics.value.map { it.timeOfDay }).containsExactly(LocalTime.of(8, 0))
        assertThat(f.scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `a bad backup changes nothing`() = runTest {
        f.logs.insert(drinkLog())
        assertThrows(BackupFormatException::class.java) { kotlinx.coroutines.runBlocking { restore("garbage") } }
        assertThat(f.logs.rows.value).hasSize(1)
        assertThat(f.scheduler.rescheduleCount).isEqualTo(0)
    }

    @Test
    fun `a failure part-way through restore leaves the old data and settings intact`() = runTest {
        f.logs.insert(drinkLog(volume = 400.0))
        f.profiles.update { it.copy(name = "Backed up") }
        f.achievements.upsert(Achievement(AchievementId.FIRST_DRINK, unlockedAt = instantAt("2026-10-20T08:30")))
        val token = backup()
        f.logs.deleteAll()
        f.logs.insert(drinkLog(volume = 999.0))
        f.cups.upsert(cup(id = 0, name = "Mug"))
        f.profiles.update { it.copy(name = "Current") }
        val cupsBefore = f.cups.rows.value
        f.achievements.failUpserts = true

        assertThrows(IllegalStateException::class.java) { kotlinx.coroutines.runBlocking { restore(token) } }

        assertThat(f.logs.rows.value.map { it.volume }).containsExactly(999.ml)
        assertThat(f.cups.rows.value).isEqualTo(cupsBefore)
        assertThat(f.profiles.state.value.name).isEqualTo("Current")
        assertThat(f.scheduler.rescheduleCount).isEqualTo(0)
    }

    @Test
    fun `a backup without an active cup keeps the current cups`() = runTest {
        f.cups.rows.value = f.cups.rows.value.map { it.copy(isArchived = true) }
        val token = backup()
        f.cups.rows.value = DefaultCups.all

        restore(token)

        assertThat(f.cups.getActive()).isNotEmpty()
    }

    @Test
    fun `restore never ends with zero active cups`() = runTest {
        f.cups.rows.value = f.cups.rows.value.map { it.copy(isArchived = true) }
        val token = backup()

        restore(token)

        assertThat(f.cups.getActive().map { it.name }).containsExactly("Water")
        assertThat(f.transactions.runs).isEqualTo(1)
    }

    @Test
    fun `csv export then import round trips the history`() = runTest {
        f.logs.insert(
            drinkLog(
                volume = 300.0,
                factor = 0.9,
                drinkTypeId = 1,
                cupName = "Coffee",
                at = instantAt("2026-10-20T08:30"),
            ),
        )
        f.logs.insert(drinkLog(volume = 250.0, at = instantAt("2026-10-21T09:45")))
        val csv = ExportCsvUseCase(f.logs, f.drinkTypes, f.clock)()
        assertThat(csv.lines().first()).isEqualTo("date,time,drink,volume_ml,hydrated_ml,cup,goal_ml")
        assertThat(csv.lines()[1]).isEqualTo("2026-10-20,08:30,Coffee,300,270,Coffee,")

        f.logs.deleteAll()
        val result = ImportCsvUseCase(f.logs, f.drinkTypes, f.evaluateAchievements, f.scheduler, f.clock)(csv)
        assertThat(result).isEqualTo(CsvImportResult(imported = 2, skippedDuplicates = 0, invalidRows = 0))
        val imported = f.logs.rows.value.sortedBy { it.loggedAt }
        assertThat(imported.map { it.hydrated.value }).containsExactly(270.0, 250.0).inOrder()
        assertThat(imported.first().drinkTypeId).isEqualTo(1L)
        assertThat(imported.all { it.source == DrinkLogSource.IMPORT }).isTrue()
        assertThat(f.scheduler.rescheduleCount).isEqualTo(1)
    }
}

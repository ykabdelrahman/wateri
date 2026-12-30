package com.wateri.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.testing.UseCaseFixture
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.unit.ml
import kotlinx.coroutines.test.runTest
import org.junit.Test

class EditAndArchiveDrinkLogUseCaseTest {
    private val f = UseCaseFixture()
    private val edit = EditDrinkLogUseCase(f.logs, f.drinkTypes, f.evaluateAchievements, f.scheduler)
    private val archive = ArchiveDrinkLogUseCase(f.logs, f.evaluateAchievements, f.scheduler)

    @Test
    fun `editing volume and time keeps the snapshot and goal and recomputes hydration`() = runTest {
        val id = f.logs.insert(drinkLog(volume = 250.0, factor = 0.9, drinkTypeId = 1, cupName = "Mug", goal = 2_000.0))
        val at = instantAt("2026-10-21T07:30")
        val updated = edit(id, 400.ml, at, newDrinkTypeId = null)!!
        assertThat(updated.volume).isEqualTo(400.ml)
        assertThat(updated.hydrated.value).isWithin(1e-9).of(360.0)
        assertThat(updated.loggedAt).isEqualTo(at)
        assertThat(updated.cupName).isEqualTo("Mug")
        assertThat(updated.goalAtLog).isEqualTo(2_000.ml)
        assertThat(f.logs.get(id)).isEqualTo(updated)
        assertThat(f.scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `changing the drink type re-snapshots it`() = runTest {
        val id = f.logs.insert(drinkLog(volume = 300.0, goal = 2_000.0))
        val espresso = DrinkCatalog.byName("Espresso")!!
        val updated = edit(id, 300.ml, instantAt("2026-10-21T10:00"), espresso.id)!!
        assertThat(updated.drinkTypeId).isEqualTo(espresso.id)
        assertThat(updated.cupName).isEqualTo("Espresso")
        assertThat(updated.cupIcon).isEqualTo(espresso.icon)
        assertThat(updated.cupColorHex).isEqualTo(espresso.colorHex)
        assertThat(updated.hydrationFactor).isEqualTo(espresso.hydrationFactor)
        assertThat(updated.hydrated.value).isWithin(1e-9).of(240.0)
        assertThat(updated.goalAtLog).isEqualTo(2_000.ml)
    }

    @Test
    fun `edits re-evaluate achievements`() = runTest {
        val id = f.logs.insert(drinkLog(volume = 250.0))
        edit(id, 2_000.ml, instantAt("2026-10-21T10:00"), null)
        assertThat(f.achievements.rows.value[AchievementId.DAILY_GOAL]?.isUnlocked).isTrue()
    }

    @Test
    fun `unknown log or drink type changes nothing`() = runTest {
        val id = f.logs.insert(drinkLog(volume = 250.0))
        assertThat(edit(99, 300.ml, instantAt("2026-10-21T10:00"), null)).isNull()
        assertThat(edit(id, 300.ml, instantAt("2026-10-21T10:00"), 999)).isNull()
        assertThat(f.logs.get(id)?.volume).isEqualTo(250.ml)
        assertThat(f.scheduler.rescheduleCount).isEqualTo(0)
    }

    @Test
    fun `archive soft deletes, re-evaluates and reschedules once`() = runTest {
        val id = f.logs.insert(drinkLog(volume = 250.0))
        assertThat(archive(id)).isTrue()
        assertThat(f.logs.get(id)?.isArchived).isTrue()
        assertThat(f.scheduler.rescheduleCount).isEqualTo(1)
        assertThat(archive(id)).isFalse()
        assertThat(archive(99)).isFalse()
        assertThat(f.scheduler.rescheduleCount).isEqualTo(1)
    }
}

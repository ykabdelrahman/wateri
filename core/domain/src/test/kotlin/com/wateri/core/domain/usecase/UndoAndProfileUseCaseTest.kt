package com.wateri.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.goal.GoalCalculator
import com.wateri.core.domain.testing.UseCaseFixture
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.unit.ml
import kotlinx.coroutines.test.runTest
import org.junit.Test

class UndoAndProfileUseCaseTest {
    private val f = UseCaseFixture()
    private val undo = UndoLastDrinkUseCase(f.logs, f.profiles, f.scheduler, f.clock)
    private val updateProfile = UpdateProfileUseCase(f.profiles, f.scheduler)

    @Test
    fun `undo archives today's newest log`() = runTest {
        f.logs.insert(drinkLog(volume = 100.0, at = instantAt("2026-10-21T09:00")))
        f.logs.insert(drinkLog(volume = 200.0, at = instantAt("2026-10-21T11:00")))
        f.logs.insert(drinkLog(volume = 300.0, at = instantAt("2026-10-20T23:00")))
        val undone = undo()
        assertThat(undone?.volume).isEqualTo(200.ml)
        assertThat(f.logs.rows.value.single { it.isArchived }.volume).isEqualTo(200.ml)
        assertThat(f.scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `undo does nothing when today is empty`() = runTest {
        f.logs.insert(drinkLog(at = instantAt("2026-10-20T10:00")))
        assertThat(undo()).isNull()
        assertThat(f.scheduler.rescheduleCount).isEqualTo(0)
    }

    @Test
    fun `profile edits recompute an automatic goal`() = runTest {
        val updated = updateProfile { it.copy(weightKg = 90.0, activityLevel = ActivityLevel.VERY_ACTIVE) }
        assertThat(updated.goal).isEqualTo(GoalCalculator(updated))
        assertThat(f.scheduler.rescheduleCount).isEqualTo(1)
    }

    @Test
    fun `manual goals are kept`() = runTest {
        val updated = updateProfile { it.copy(goal = 3_100.ml, goalIsManual = true) }
        assertThat(updated.goal).isEqualTo(3_100.ml)
        val heavier = updateProfile { it.copy(weightKg = 100.0) }
        assertThat(heavier.goal).isEqualTo(3_100.ml)
        val automatic = updateProfile { it.copy(goalIsManual = false) }
        assertThat(automatic.goal).isEqualTo(GoalCalculator(automatic))
    }
}

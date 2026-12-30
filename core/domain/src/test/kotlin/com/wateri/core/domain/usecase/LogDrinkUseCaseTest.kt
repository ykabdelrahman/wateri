package com.wateri.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.testing.UseCaseFixture
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.ml
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Test

class LogDrinkUseCaseTest {
    private val f = UseCaseFixture()

    @Test
    fun `logging a cup snapshots it and computes hydration`() = runTest {
        val result = f.logDrink(LogDrinkRequest.fromCup(DefaultCups.all[1]))
        val stored = f.logs.rows.value.single()
        assertThat(stored).isEqualTo(result.log)
        assertThat(stored.cupName).isEqualTo("Tea")
        assertThat(stored.volume).isEqualTo(180.ml)
        assertThat(stored.hydrated).isEqualTo(180.ml)
        assertThat(stored.loggedAt).isEqualTo(f.clock.now)
        assertThat(stored.source).isEqualTo(DrinkLogSource.APP)
    }

    @Test
    fun `other drinks apply their hydration factor and custom time`() = runTest {
        val coffee = DrinkCatalog.byId(DrinkCatalog.COFFEE_ID)!!
        val at = instantAt("2026-10-21T08:15")
        val result = f.logDrink(LogDrinkRequest.fromDrinkType(coffee, 300.ml, loggedAt = at))
        assertThat(result.log.hydrated.value).isWithin(1e-9).of(270.0)
        assertThat(result.log.loggedAt).isEqualTo(at)
        assertThat(result.log.cupColorHex).isEqualTo(coffee.colorHex)
    }

    @Test
    fun `a cup still carrying an old factor above one logs at its volume`() = runTest {
        val oldMilkCup = DefaultCups.all[0].copy(hydrationFactor = HydrationFactor(1.2))
        val result = f.logDrink(LogDrinkRequest.fromCup(oldMilkCup))
        assertThat(result.log.hydrated).isEqualTo(result.log.volume)
        assertThat(result.log.hydrationFactor.value).isEqualTo(1.0)
    }

    @Test
    fun `first log unlocks and persists first drink and other drink`() = runTest {
        val coffee = DrinkCatalog.byId(DrinkCatalog.COFFEE_ID)!!
        val result = f.logDrink(LogDrinkRequest.fromDrinkType(coffee, 200.ml))
        assertThat(result.newAchievements).containsExactly(AchievementId.FIRST_DRINK, AchievementId.OTHER_DRINK)
        assertThat(f.achievements.rows.value[AchievementId.FIRST_DRINK]?.unlockedAt).isEqualTo(f.clock.now)
        val second = f.logDrink(LogDrinkRequest.fromCup(DefaultCups.all[0]))
        assertThat(second.newAchievements).isEmpty()
    }

    @Test
    fun `reaching the goal unlocks daily goal`() = runTest {
        f.logDrink(LogDrinkRequest.fromCup(DefaultCups.all[3].copy(volume = 1_500.ml)))
        val result = f.logDrink(LogDrinkRequest.fromCup(DefaultCups.all[3]))
        assertThat(result.newAchievements).contains(AchievementId.DAILY_GOAL)
    }

    @Test
    fun `every log reschedules reminders`() = runTest {
        f.logDrink(LogDrinkRequest.fromCup(DefaultCups.all[0]))
        f.logDrink(LogDrinkRequest.fromCup(DefaultCups.all[0]))
        assertThat(f.scheduler.rescheduleCount).isEqualTo(2)
    }

    @Test
    fun `zero volume is rejected`() = runTest {
        assertThrows(IllegalArgumentException::class.java) {
            kotlinx.coroutines.runBlocking {
                f.logDrink(LogDrinkRequest.fromCup(DefaultCups.all[0].copy(volume = Milliliters.ZERO)))
            }
        }
        assertThat(f.logs.rows.value).isEmpty()
    }

    @Test
    fun `progress shared unlocks once`() = runTest {
        val share = MarkProgressSharedUseCase(f.evaluateAchievements)
        assertThat(share()).containsExactly(AchievementId.PROGRESS_SHARED)
        assertThat(share()).isEmpty()
        assertThat(f.evaluateAchievements()).isEmpty()
    }
}

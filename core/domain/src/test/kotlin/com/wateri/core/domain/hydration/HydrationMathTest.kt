package com.wateri.core.domain.hydration

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.ml
import org.junit.Test

class HydrationMathTest {
    @Test
    fun `hydrated volume applies the factor`() {
        assertThat(HydrationMath.hydrated(500.ml, HydrationFactor(0.9))).isEqualTo(Milliliters(450.0))
        assertThat(HydrationMath.hydrated(250.ml, HydrationFactor(1.2)).value).isWithin(1e-9).of(300.0)
    }

    @Test
    fun `percent is unclamped and zero for a zero goal`() {
        assertThat(HydrationMath.percent(1_350.ml, 2_700.ml)).isEqualTo(50.0)
        assertThat(HydrationMath.percent(4_050.ml, 2_700.ml)).isEqualTo(150.0)
        assertThat(HydrationMath.percent(500.ml, Milliliters.ZERO)).isEqualTo(0.0)
    }

    @Test
    fun `remaining never goes below zero`() {
        assertThat(HydrationMath.remaining(1_000.ml, 2_700.ml)).isEqualTo(1_700.ml)
        assertThat(HydrationMath.remaining(3_000.ml, 2_700.ml)).isEqualTo(Milliliters.ZERO)
    }

    @Test
    fun `total sums hydrated volume of non archived logs`() {
        val logs = listOf(
            drinkLog(id = 1, volume = 250.0, factor = 1.0),
            drinkLog(id = 2, volume = 500.0, factor = 0.9),
            drinkLog(id = 3, volume = 1_000.0, factor = 1.0, archived = true),
        )
        assertThat(HydrationMath.total(logs)).isEqualTo(Milliliters(700.0))
    }

    @Test
    fun `progress bundles total percent and remaining`() {
        val progress = DailyProgress.of(listOf(drinkLog(id = 1, volume = 675.0)), 2_700.ml)
        assertThat(progress.total).isEqualTo(675.ml)
        assertThat(progress.percent).isEqualTo(25.0)
        assertThat(progress.remaining).isEqualTo(2_025.ml)
        assertThat(progress.isGoalReached).isFalse()
    }
}

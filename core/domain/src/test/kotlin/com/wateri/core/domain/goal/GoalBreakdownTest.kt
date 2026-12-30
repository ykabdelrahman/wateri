package com.wateri.core.domain.goal

import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import org.junit.Test

class GoalBreakdownTest {
    private fun profile(
        weightKg: Double = 70.0,
        gender: Gender = Gender.FEMALE,
        activity: ActivityLevel = ActivityLevel.SEDENTARY,
        climate: Climate = Climate.TEMPERATE,
    ) = Profile(
        name = "",
        gender = gender,
        weightKg = weightKg,
        weightUnit = WeightUnit.KG,
        activityLevel = activity,
        climate = climate,
        goal = Milliliters.ZERO,
        goalIsManual = false,
        volumeUnit = VolumeUnit.ML,
        characterId = CharacterId.DEFAULT,
    )

    private val weights = listOf(30.0, 45.5, 61.5, 70.0, 70.2, 82.3, 100.0, 135.0, 200.0)

    private val everyProfile: List<Profile> = weights.flatMap { w ->
        Gender.entries.flatMap { g ->
            ActivityLevel.entries.flatMap { a -> Climate.entries.map { c -> profile(w, g, a, c) } }
        }
    }

    @Test
    fun `parts plus rounding equal calculate for every profile`() {
        everyProfile.forEach { p ->
            val b = GoalCalculator.breakdown(p)
            val total = GoalCalculator.calculate(p).value
            assertThat(b.total.value).isEqualTo(total)
            assertThat(b.partsMl + b.roundingMl).isWithin(1e-6).of(total)
        }
    }

    @Test
    fun `the rounding line stays within the formula's 10 ml rounding`() {
        everyProfile.forEach { p ->
            assertThat(Math.abs(GoalCalculator.breakdown(p).roundingMl)).isAtMost(10.0)
        }
    }

    @Test
    fun `shown lines add up to the goal exactly`() {
        everyProfile.forEach { p ->
            val lines = GoalCalculator.breakdown(p).displayLines()
            val sum = lines.baselineMl + lines.weightMl + lines.activityMl + lines.sexMl + lines.pregnancyMl +
                lines.climateMl + lines.roundingMl
            assertThat(sum).isWithin(1e-6).of(lines.totalMl)
            assertThat(lines.baselineMl % 10.0).isWithin(1e-9).of(0.0)
        }
    }

    @Test
    fun `sedentary adds no activity and only men get a sex line`() {
        val sedentary = GoalCalculator.breakdown(profile(activity = ActivityLevel.SEDENTARY))
        assertThat(sedentary.activityMl).isWithin(1e-6).of(0.0)
        Gender.entries.filter { it != Gender.MALE }.forEach { g ->
            assertThat(GoalCalculator.breakdown(profile(gender = g, activity = ActivityLevel.MODERATE)).sexMl)
                .isEqualTo(0.0)
        }
        val man = GoalCalculator.breakdown(profile(gender = Gender.MALE, activity = ActivityLevel.MODERATE))
        assertThat(man.sexMl).isGreaterThan(0.0)
    }

    @Test
    fun `activity grows with the activity level`() {
        val parts = ActivityLevel.entries.map { GoalCalculator.breakdown(profile(activity = it)).activityMl }
        assertThat(parts).isInStrictOrder()
    }

    @Test
    fun `fixed extras for pregnancy breastfeeding and climate`() {
        assertThat(GoalCalculator.breakdown(profile(gender = Gender.PREGNANT)).pregnancyMl).isEqualTo(300.0)
        assertThat(GoalCalculator.breakdown(profile(gender = Gender.BREASTFEEDING)).pregnancyMl).isEqualTo(700.0)
        assertThat(GoalCalculator.breakdown(profile(climate = Climate.HOT)).climateMl).isEqualTo(500.0)
        assertThat(GoalCalculator.breakdown(profile(climate = Climate.COLD)).climateMl).isEqualTo(200.0)
        assertThat(GoalCalculator.breakdown(profile()).climateMl).isEqualTo(0.0)
    }

    @Test
    fun `weight line grows with weight`() {
        val light = GoalCalculator.breakdown(profile(weightKg = 50.0)).weightMl
        val heavy = GoalCalculator.breakdown(profile(weightKg = 100.0)).weightMl
        assertThat(heavy).isGreaterThan(light)
        assertThat(heavy).isWithin(1.0).of(light * 2)
    }
}

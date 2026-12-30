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

class GoalCalculatorTest {
    private fun profile(
        weightKg: Double = 70.2,
        gender: Gender = Gender.MALE,
        activity: ActivityLevel = ActivityLevel.MODERATE,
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

    private fun goalMl(profile: Profile) = GoalCalculator(profile).value

    private fun goalOz(profile: Profile) = GoalCalculator(profile).toUnit(VolumeUnit.US_OZ)

    @Test
    fun `70_2 kg male moderate temperate is 2700 ml like the recording`() {
        assertThat(goalMl(profile())).isWithin(1.0).of(2_700.0)
    }

    @Test
    fun `156 lb female very active is 118 oz like the help center`() {
        val p =
            profile(
                weightKg = WeightUnit.LB.toKilograms(156.0),
                gender = Gender.FEMALE,
                activity = ActivityLevel.VERY_ACTIVE,
            )
        assertThat(goalOz(p).toInt()).isEqualTo(118)
    }

    @Test
    fun `156 lb female sedentary is 65 oz like the help center`() {
        val p =
            profile(
                weightKg = WeightUnit.LB.toKilograms(156.0),
                gender = Gender.FEMALE,
                activity = ActivityLevel.SEDENTARY,
            )
        assertThat(goalOz(p).toInt()).isEqualTo(65)
    }

    @Test
    fun `goal is a whole number of millilitres`() {
        val ml = goalMl(profile(weightKg = 83.4))
        assertThat(ml % 1.0).isEqualTo(0.0)
    }

    @Test
    fun `activity levels increase the goal monotonically`() {
        val goals = ActivityLevel.entries.map { goalMl(profile(activity = it)) }
        assertThat(goals).isInStrictOrder()
    }

    @Test
    fun `climate adds 500 ml hot and 200 ml cold`() {
        val temperate = goalMl(profile())
        assertThat(goalMl(profile(climate = Climate.HOT)) - temperate).isWithin(11.0).of(500.0)
        assertThat(goalMl(profile(climate = Climate.COLD)) - temperate).isWithin(11.0).of(200.0)
    }

    @Test
    fun `pregnancy adds 300 ml and breastfeeding 700 ml over female`() {
        val female = goalMl(profile(gender = Gender.FEMALE))
        assertThat(goalMl(profile(gender = Gender.PREGNANT)) - female).isWithin(11.0).of(300.0)
        assertThat(goalMl(profile(gender = Gender.BREASTFEEDING)) - female).isWithin(11.0).of(700.0)
    }

    @Test
    fun `other gender uses the female coefficient`() {
        assertThat(goalMl(profile(gender = Gender.OTHER))).isEqualTo(goalMl(profile(gender = Gender.FEMALE)))
    }

    @Test
    fun `male needs more than female at equal weight`() {
        assertThat(goalMl(profile(gender = Gender.MALE))).isGreaterThan(goalMl(profile(gender = Gender.FEMALE)))
    }

    @Test
    fun `every combination yields a positive goal`() {
        for (g in Gender.entries) {
            for (a in ActivityLevel.entries) {
                for (c in Climate.entries) {
                    assertThat(goalMl(profile(gender = g, activity = a, climate = c))).isGreaterThan(1_000.0)
                }
            }
        }
    }
}

package com.wateri.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.testing.UseCaseFixture
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.profile.ActivityLevel
import com.wateri.core.model.profile.Climate
import com.wateri.core.model.profile.Gender
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import com.wateri.core.model.unit.ml
import kotlinx.coroutines.test.runTest
import org.junit.Test

class OnboardingAndResetUseCaseTest {
    private val f = UseCaseFixture()
    private val answers = OnboardingAnswers(
        name = "  Mona ",
        gender = Gender.MALE,
        weightKg = 70.2,
        weightUnit = WeightUnit.KG,
        activityLevel = ActivityLevel.MODERATE,
        climate = Climate.TEMPERATE,
        volumeUnit = VolumeUnit.US_OZ,
    )

    @Test
    fun `onboarding saves the profile with the computed goal`() = runTest {
        val profile = CompleteOnboardingUseCase(f.profiles, f.settings, f.scheduler, f.clock)(answers)
        assertThat(profile.name).isEqualTo("Mona")
        assertThat(profile.goal.value).isWithin(1.0).of(2_700.0)
        assertThat(profile.goalIsManual).isFalse()
        assertThat(profile.volumeUnit).isEqualTo(VolumeUnit.US_OZ)
        assertThat(f.settings.state.value.onboardingCompleted).isTrue()
        assertThat(f.scheduler.rescheduleCount).isEqualTo(1)
        assertThat(CompleteOnboardingUseCase.previewGoal(answers, f.profiles.state.value)).isEqualTo(profile.goal)
    }

    @Test
    fun `an overridden goal becomes manual`() = runTest {
        val profile =
            CompleteOnboardingUseCase(
                f.profiles,
                f.settings,
                f.scheduler,
                f.clock,
            )(answers.copy(goalOverride = 3_000.ml))
        assertThat(profile.goal).isEqualTo(3_000.ml)
        assertThat(profile.goalIsManual).isTrue()
    }

    @Test
    fun `reset deletes history and achievement progress`() = runTest {
        f.logs.insert(drinkLog())
        f.achievements.upsert(Achievement(AchievementId.FIRST_DRINK, unlockedAt = f.clock.now, progress = 1f))
        ResetDataUseCase(f.logs, f.achievements, f.scheduler)()
        assertThat(f.logs.rows.value).isEmpty()
        assertThat(f.achievements.getAll().none { it.isUnlocked || it.progress > 0f }).isTrue()
        assertThat(f.scheduler.rescheduleCount).isEqualTo(1)
    }
}

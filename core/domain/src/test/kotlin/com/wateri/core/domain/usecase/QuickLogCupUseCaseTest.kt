package com.wateri.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.achievement.AchievementNotifier
import com.wateri.core.domain.testing.UseCaseFixture
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.unit.ml
import kotlinx.coroutines.test.runTest
import org.junit.Test

class QuickLogCupUseCaseTest {
    private class RecordingNotifier : AchievementNotifier {
        val posted = mutableListOf<Set<AchievementId>>()

        override fun notifyUnlocked(ids: Set<AchievementId>) {
            posted += ids
        }
    }

    private val f = UseCaseFixture()
    private val notifier = RecordingNotifier()
    private val quickLog = QuickLogCupUseCase(f.cups, f.logDrink, f.settings, notifier)

    @Test
    fun `logs a cup with its source and ignores unknown cups`() = runTest {
        quickLog.logCup(4, DrinkLogSource.NOTIFICATION)
        assertThat(quickLog.logCup(99, DrinkLogSource.NOTIFICATION)).isEmpty()

        val stored = f.logs.rows.value.single()
        assertThat(stored.volume).isEqualTo(500.ml)
        assertThat(stored.source).isEqualTo(DrinkLogSource.NOTIFICATION)
    }

    @Test
    fun `a notification log that unlocks an achievement posts it and returns it`() = runTest {
        val unlocked = quickLog.logCup(1, DrinkLogSource.NOTIFICATION)

        assertThat(unlocked).contains(AchievementId.FIRST_DRINK)
        assertThat(notifier.posted).containsExactly(unlocked)
    }

    @Test
    fun `a widget log posts too`() = runTest {
        quickLog.logCup(1, DrinkLogSource.WIDGET)

        assertThat(notifier.posted.single()).contains(AchievementId.FIRST_DRINK)
    }

    @Test
    fun `nothing is posted when the setting is off`() = runTest {
        f.settings.update { it.copy(achievementNotifications = false) }

        val unlocked = quickLog.logCup(1, DrinkLogSource.NOTIFICATION)

        assertThat(unlocked).contains(AchievementId.FIRST_DRINK)
        assertThat(notifier.posted).isEmpty()
    }

    @Test
    fun `a shortcut log returns the achievements for the in-app celebration and posts nothing`() = runTest {
        val unlocked = quickLog.logCup(1, DrinkLogSource.SHORTCUT)

        assertThat(unlocked).contains(AchievementId.FIRST_DRINK)
        assertThat(notifier.posted).isEmpty()
    }

    @Test
    fun `a log that unlocks nothing posts nothing`() = runTest {
        quickLog.logCup(1, DrinkLogSource.NOTIFICATION)
        notifier.posted.clear()

        assertThat(quickLog.logCup(1, DrinkLogSource.NOTIFICATION)).isEmpty()
        assertThat(notifier.posted).isEmpty()
    }
}

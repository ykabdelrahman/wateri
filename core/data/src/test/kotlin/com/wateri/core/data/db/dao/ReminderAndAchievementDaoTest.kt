package com.wateri.core.data.db.dao

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.data.db.WateriDatabase
import com.wateri.core.data.db.entity.AchievementEntity
import com.wateri.core.data.db.entity.ReminderEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderAndAchievementDaoTest {
    private val db: WateriDatabase = inMemoryDatabase()
    private val reminders = db.reminderDao()
    private val achievements = db.achievementDao()

    @After
    fun close() = db.close()

    @Test
    fun `reminders come back ordered by time of day`() = runTest {
        reminders.upsert(ReminderEntity(0, timeOfDaySeconds = 15 * 3_600, isEnabled = true, isDefault = true))
        reminders.upsert(ReminderEntity(0, timeOfDaySeconds = 9 * 3_600, isEnabled = false, isDefault = false))

        assertThat(reminders.getAll().map { it.timeOfDaySeconds }).containsExactly(32_400, 54_000).inOrder()
        assertThat(reminders.observeAll().first()).hasSize(2)
    }

    @Test
    fun `reminder upsert updates an existing slot and delete removes it`() = runTest {
        val id = reminders.upsert(ReminderEntity(0, timeOfDaySeconds = 3_600, isEnabled = true, isDefault = false))
        reminders.upsert(ReminderEntity(id, timeOfDaySeconds = 7_200, isEnabled = false, isDefault = false))

        val updated = ReminderEntity(id, timeOfDaySeconds = 7_200, isEnabled = false, isDefault = false)
        assertThat(reminders.getAll().single()).isEqualTo(updated)

        reminders.delete(id)
        assertThat(reminders.getAll()).isEmpty()
    }

    @Test
    fun `achievement upsert replaces progress and unlock time by id`() = runTest {
        achievements.upsert(AchievementEntity("FIRST_DRINK", unlockedAt = null, progress = 0.5f))
        achievements.upsert(AchievementEntity("FIRST_DRINK", unlockedAt = 1_000L, progress = 1f))
        achievements.upsert(AchievementEntity("STREAK_7", unlockedAt = null, progress = 0.1f))

        val byId = achievements.getAll().associateBy { it.id }
        assertThat(byId.keys).containsExactly("FIRST_DRINK", "STREAK_7")
        assertThat(byId.getValue("FIRST_DRINK")).isEqualTo(AchievementEntity("FIRST_DRINK", 1_000L, 1f))
        assertThat(achievements.observeAll().first()).hasSize(2)
    }
}

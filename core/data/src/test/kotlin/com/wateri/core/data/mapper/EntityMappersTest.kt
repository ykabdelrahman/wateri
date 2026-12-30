package com.wateri.core.data.mapper

import com.google.common.truth.Truth.assertThat
import com.wateri.core.data.SAMPLE_LOG
import com.wateri.core.data.db.entity.AchievementEntity
import com.wateri.core.data.db.entity.DrinkLogEntity
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.reminder.Reminder
import java.time.Instant
import java.time.LocalTime
import org.junit.Test

class EntityMappersTest {
    @Test
    fun `drink log round trips with millisecond precision`() {
        assertThat(SAMPLE_LOG.toEntity().toModel()).isEqualTo(SAMPLE_LOG)
        assertThat(SAMPLE_LOG.toEntity().loggedAt).isEqualTo(SAMPLE_LOG.loggedAt.toEpochMilli())
    }

    @Test
    fun `unknown source and out of range factor are tolerated`() {
        val row: DrinkLogEntity = SAMPLE_LOG.toEntity().copy(source = "SIRI", hydrationFactor = 7.0)
        val model = row.toModel()
        assertThat(model.source).isEqualTo(DrinkLogSource.APP)
        assertThat(model.hydrationFactor.value).isEqualTo(2.0)
    }

    @Test
    fun `cups drink types and reminders round trip`() {
        DefaultCups.all.forEach { assertThat(it.toEntity().toModel()).isEqualTo(it) }
        DrinkCatalog.all.forEach { assertThat(it.toEntity().toModel()).isEqualTo(it) }
        val reminder = Reminder(3, LocalTime.of(21, 30), isEnabled = false, isDefault = true)
        assertThat(reminder.toEntity().timeOfDaySeconds).isEqualTo(77_400)
        assertThat(reminder.toEntity().toModel()).isEqualTo(reminder)
    }

    @Test
    fun `achievements round trip and unknown ids are dropped`() {
        val unlocked = Achievement(AchievementId.BARREL_5, Instant.parse("2026-01-02T03:04:05Z"), 1f)
        assertThat(unlocked.toEntity().toModelOrNull()).isEqualTo(unlocked)
        assertThat(AchievementEntity("RETIRED_BADGE", null, 0.5f).toModelOrNull()).isNull()
        assertThat(AchievementEntity("NEW_CUP", null, 3f).toModelOrNull()?.progress).isEqualTo(1f)
    }

    @Test
    fun `missing or invalid goal snapshots map to null`() {
        assertThat(SAMPLE_LOG.copy(goalAtLog = null).toEntity().goalAtLogMl).isNull()
        assertThat(SAMPLE_LOG.toEntity().copy(goalAtLogMl = 0.0).toModel().goalAtLog).isNull()
        assertThat(SAMPLE_LOG.toEntity().goalAtLogMl).isEqualTo(2_700.0)
    }

    @Test
    fun `a row read by id keeps its archived flag and every field`() {
        // DrinkLogDao.get(id) returns archived rows too; the mapper must not drop that state.
        val row = SAMPLE_LOG.toEntity()
        assertThat(row.isArchived).isTrue()
        assertThat(row.toModel()).isEqualTo(SAMPLE_LOG)
        assertThat(SAMPLE_LOG.copy(isArchived = false).toEntity().toModel().isArchived).isFalse()
    }
}

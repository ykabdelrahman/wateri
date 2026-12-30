package com.wateri.core.data.repository

import com.google.common.truth.Truth.assertThat
import com.wateri.core.common.time.AppClock
import com.wateri.core.data.db.entity.AchievementEntity
import com.wateri.core.data.time.AppClockAdapter
import com.wateri.core.model.achievement.AchievementId
import java.time.Instant
import java.time.ZoneId
import org.junit.Test

class RepositoryHelpersTest {
    @Test
    fun `upsert id prefers the generated row id and falls back to the requested id`() {
        assertThat(upsertedId(requestedId = 0, rowId = 12)).isEqualTo(12)
        assertThat(upsertedId(requestedId = 5, rowId = -1)).isEqualTo(5)
    }

    @Test
    fun `achievement list is complete and in enum order`() {
        val all = RoomAchievementRepository.complete(listOf(AchievementEntity("NEW_CUP", 1_000L, 1f)))
        assertThat(all.map { it.id }).isEqualTo(AchievementId.entries)
        assertThat(all.single { it.isUnlocked }.id).isEqualTo(AchievementId.NEW_CUP)
    }

    @Test
    fun `clock adapter follows the app clock zone and time`() {
        var zone = ZoneId.of("Africa/Cairo")
        val appClock = object : AppClock {
            override fun now(): Instant = Instant.parse("2026-10-21T10:00:00Z")

            override fun zone(): ZoneId = zone
        }
        val clock = AppClockAdapter(appClock)
        assertThat(clock.instant()).isEqualTo(appClock.now())
        zone = ZoneId.of("Asia/Tokyo")
        assertThat(clock.zone).isEqualTo(ZoneId.of("Asia/Tokyo"))
        assertThat(clock.withZone(ZoneId.of("UTC")).zone).isEqualTo(ZoneId.of("UTC"))
    }
}

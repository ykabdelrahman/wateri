package com.wateri.core.domain.reminder

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.testing.TEST_ZONE
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.reminder.ReminderSettings
import org.junit.Test

class SummaryAndRequiredPercentTest {
    private val settings = ReminderSettings(start = time("08:00"), end = time("20:00"))

    @Test
    fun `summary fires at the window end`() {
        val summary = SummaryPlanner.planDay(settings, WEDNESDAY, TEST_ZONE)
        assertThat(summary?.at?.local()).isEqualTo("2026-10-21T20:00")
        assertThat(summary?.day).isEqualTo(WEDNESDAY)
    }

    @Test
    fun `summary disabled plans nothing`() {
        assertThat(SummaryPlanner.planDay(settings.copy(summaryEnabled = false), WEDNESDAY, TEST_ZONE)).isNull()
        assertThat(SummaryPlanner.next(settings.copy(summaryEnabled = false), instantAt("2026-10-21T09:00"), TEST_ZONE))
            .isNull()
    }

    @Test
    fun `summary ignores the master toggle`() {
        assertThat(SummaryPlanner.planDay(settings.copy(isEnabled = false), WEDNESDAY, TEST_ZONE)).isNotNull()
    }

    @Test
    fun `next summary is today until it passes then tomorrow`() {
        assertThat(SummaryPlanner.next(settings, instantAt("2026-10-21T19:59"), TEST_ZONE)?.at?.local())
            .isEqualTo("2026-10-21T20:00")
        val tomorrow = SummaryPlanner.next(settings, instantAt("2026-10-21T20:00"), TEST_ZONE)
        assertThat(tomorrow?.at?.local()).isEqualTo("2026-10-22T20:00")
        assertThat(tomorrow?.day).isEqualTo(WEDNESDAY.plusDays(1))
    }

    @Test
    fun `summary after midnight belongs to the previous day`() {
        val night = settings.copy(start = time("10:00"), end = time("01:00"))
        val summary = SummaryPlanner.next(night, instantAt("2026-10-22T00:30"), TEST_ZONE)
        assertThat(summary?.at?.local()).isEqualTo("2026-10-22T01:00")
        assertThat(summary?.day).isEqualTo(WEDNESDAY)
    }

    @Test
    fun `required percent is the elapsed share of the window`() {
        fun at(now: String) = RequiredPercent.at(instantAt(now), planned(), settings, TEST_ZONE)
        assertThat(at("2026-10-21T07:00")).isEqualTo(0)
        assertThat(at("2026-10-21T08:00")).isEqualTo(0)
        assertThat(at("2026-10-21T14:00")).isEqualTo(50)
        assertThat(at("2026-10-21T17:00")).isEqualTo(75)
        assertThat(at("2026-10-21T23:00")).isEqualTo(100)
    }

    @Test
    fun `required percent of a checkpoint is its own percent`() {
        val checkpoint = planned(checkpointPercent = 60)
        assertThat(RequiredPercent.at(instantAt("2026-10-21T08:00"), checkpoint, settings, TEST_ZONE)).isEqualTo(60)
    }
}

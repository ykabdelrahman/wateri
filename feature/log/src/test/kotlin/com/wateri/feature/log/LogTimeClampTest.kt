package com.wateri.feature.log

import com.google.common.truth.Truth.assertThat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Test

class LogTimeClampTest {
    private val now = LocalDateTime.of(2026, 10, 22, 14, 30, 45)

    @Test
    fun `future dates become today`() {
        assertThat(LogTimeClamp.clamp(LocalDate.of(2026, 10, 25), LocalTime.of(9, 0), now))
            .isEqualTo(LocalDate.of(2026, 10, 22) to LocalTime.of(9, 0))
    }

    @Test
    fun `a later time today becomes now, to the minute`() {
        assertThat(LogTimeClamp.clamp(LocalDate.of(2026, 10, 22), LocalTime.of(18, 0), now))
            .isEqualTo(LocalDate.of(2026, 10, 22) to LocalTime.of(14, 30))
    }

    @Test
    fun `a future date with a late time clamps both`() {
        assertThat(LogTimeClamp.clamp(LocalDate.of(2026, 11, 1), LocalTime.of(23, 0), now))
            .isEqualTo(LocalDate.of(2026, 10, 22) to LocalTime.of(14, 30))
    }

    @Test
    fun `past days keep any time`() {
        assertThat(LogTimeClamp.clamp(LocalDate.of(2026, 10, 21), LocalTime.of(23, 0), now))
            .isEqualTo(LocalDate.of(2026, 10, 21) to LocalTime.of(23, 0))
    }

    @Test
    fun `earlier times today are kept`() {
        assertThat(LogTimeClamp.clamp(LocalDate.of(2026, 10, 22), LocalTime.of(8, 15), now))
            .isEqualTo(LocalDate.of(2026, 10, 22) to LocalTime.of(8, 15))
    }
}

package com.wateri.core.domain.achievement

import com.google.common.truth.Truth.assertThat
import java.time.LocalDate
import org.junit.Test

class StreaksTest {
    private val d = LocalDate.of(2026, 10, 21)

    @Test
    fun `longest finds the best run across gaps and month ends`() {
        val days = setOf(d.minusDays(10), d.minusDays(9), d.minusDays(5), d.minusDays(4), d.minusDays(3), d)
        assertThat(Streaks.longest(days)).isEqualTo(3)
        assertThat(Streaks.longest(emptySet())).isEqualTo(0)
        val acrossMonth = setOf(LocalDate.of(2026, 1, 31), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 2))
        assertThat(Streaks.longest(acrossMonth)).isEqualTo(3)
    }

    @Test
    fun `current counts back from today or yesterday`() {
        assertThat(Streaks.current(setOf(d, d.minusDays(1)), d)).isEqualTo(2)
        assertThat(Streaks.current(setOf(d.minusDays(1), d.minusDays(2)), d)).isEqualTo(2)
        assertThat(Streaks.current(setOf(d.minusDays(2)), d)).isEqualTo(0)
    }
}

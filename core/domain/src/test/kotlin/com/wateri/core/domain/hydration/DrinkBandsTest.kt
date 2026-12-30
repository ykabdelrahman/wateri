package com.wateri.core.domain.hydration

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.domain.testing.instantAt
import com.wateri.core.model.appearance.AppSettings
import org.junit.Test

class DrinkBandsTest {
    private val water1 = drinkLog(id = 1, volume = 500.0, at = instantAt("2026-10-21T08:00"))
    private val coffee = drinkLog(id = 2, volume = 250.0, drinkTypeId = 1, at = instantAt("2026-10-21T09:00"))
        .copy(cupColorHex = "#483521")
    private val water2 = drinkLog(id = 3, volume = 250.0, at = instantAt("2026-10-21T10:00"))
    private val logs = listOf(water2, coffee, water1)

    @Test
    fun `group by type gives one band per type in first-drink order`() {
        val bands = DrinkBands.of(logs, colorFill = true, groupByType = true)
        assertThat(bands).containsExactly(DrinkBand("#3498db", 0.75f), DrinkBand("#483521", 0.25f)).inOrder()
    }

    @Test
    fun `ungrouped bands follow time order and merge same-colour neighbours`() {
        val bands = DrinkBands.of(logs, colorFill = true, groupByType = false)
        assertThat(bands).containsExactly(
            DrinkBand("#3498db", 0.5f),
            DrinkBand("#483521", 0.25f),
            DrinkBand("#3498db", 0.25f),
        ).inOrder()
        val sameColour = listOf(water1, water2.copy(cupColorHex = "#3498DB"))
        assertThat(
            DrinkBands.of(sameColour, colorFill = true, groupByType = false),
        ).containsExactly(DrinkBand("#3498db", 1f))
    }

    @Test
    fun `colour fill off is one water band`() {
        assertThat(DrinkBands.of(logs, AppSettings(colorFill = false))).containsExactly(DrinkBand(null, 1f))
    }

    @Test
    fun `archived and empty days give no bands and fractions sum to one`() {
        assertThat(DrinkBands.of(emptyList(), AppSettings())).isEmpty()
        assertThat(DrinkBands.of(listOf(water1.copy(isArchived = true)), AppSettings())).isEmpty()
        val sum = DrinkBands.of(logs + coffee.copy(id = 9, isArchived = true), AppSettings()).sumOf {
            it.fraction.toDouble()
        }
        assertThat(sum).isWithin(1e-6).of(1.0)
    }

    @Test
    fun `settings overload reads colour fill and grouping`() {
        val grouped = DrinkBands.of(logs, AppSettings(colorFill = true, groupFillByType = true))
        assertThat(grouped).isEqualTo(DrinkBands.of(logs, colorFill = true, groupByType = true))
    }
}

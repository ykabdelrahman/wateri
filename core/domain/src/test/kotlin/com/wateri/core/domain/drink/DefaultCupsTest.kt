package com.wateri.core.domain.drink

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DefaultCupsTest {
    @Test
    fun `four cups as in the recording`() {
        val cups = DefaultCups.all
        assertThat(cups.map { it.name to it.volume.value }).containsExactly(
            "Water" to 250.0,
            "Tea" to 180.0,
            "Smoothie" to 420.0,
            "Water" to 500.0,
        ).inOrder()
        assertThat(cups.map { it.orderIndex }).isEqualTo(listOf(0, 1, 2, 3))
        assertThat(DefaultCups.ids).containsExactly(1L, 2L, 3L, 4L)
    }

    @Test
    fun `cups inherit icon colour and factor from their drink type`() {
        val tea = DefaultCups.all[1]
        val type = DrinkCatalog.byId(tea.drinkTypeId)!!
        assertThat(tea.icon).isEqualTo(type.icon)
        assertThat(tea.colorHex).isEqualTo(type.colorHex)
        assertThat(tea.hydrationFactor).isEqualTo(type.hydrationFactor)
        assertThat(DefaultCups.all[0].colorHex).isEqualTo("#3498db")
    }
}

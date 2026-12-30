package com.wateri.core.model.drink

import com.wateri.core.model.unit.Milliliters

/** A one-tap logging preset ("My Cups"). The first three appear as notification quick actions. */
data class Cup(
    val id: Long,
    val orderIndex: Int,
    val name: String,
    val volume: Milliliters,
    val icon: String,
    val colorHex: String,
    val drinkTypeId: Long,
    val hydrationFactor: HydrationFactor,
    val isArchived: Boolean = false,
) {
    companion object {
        const val DEFAULT_ICON = "small_water"
        const val DEFAULT_COLOR_HEX = "#3498db"
    }
}

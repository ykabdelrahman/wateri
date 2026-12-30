package com.wateri.core.model.drink

/**
 * A kind of beverage (Water, Coffee, Tea…). 59 are seeded; users may add custom ones. [caffeineMgPer100ml] is
 * kept for old backups only: nothing shows or reads it. [isArchived] marks a deleted custom drink that logs or
 * cups still point at; it is hidden everywhere a drink can be picked.
 */
data class DrinkType(
    val id: Long,
    val name: String,
    val icon: String,
    val colorHex: String,
    val hydrationFactor: HydrationFactor,
    val caffeineMgPer100ml: Double,
    val isActive: Boolean,
    val orderIndex: Int,
    val isCustom: Boolean,
    val isArchived: Boolean = false,
)

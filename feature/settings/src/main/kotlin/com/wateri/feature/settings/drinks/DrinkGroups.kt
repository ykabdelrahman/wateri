package com.wateri.feature.settings.drinks

import androidx.annotation.StringRes
import com.wateri.core.model.drink.DrinkType
import com.wateri.feature.settings.R

/** Catalogue groups of the Other Drinks screen, like the original's sections. */
enum class DrinkGroup(@param:StringRes val title: Int) {
    WATER(R.string.settings_group_water),
    COFFEE(R.string.settings_group_coffee),
    TEA(R.string.settings_group_tea),
    MILK(R.string.settings_group_milk),
    JUICE(R.string.settings_group_juice),
    SOFT_DRINKS(R.string.settings_group_soft),
    OTHER(R.string.settings_group_other),
    CUSTOM(R.string.settings_group_custom),
}

/**
 * Seeded drink ids (stable, see `DrinkCatalog`) → group. Custom types form their own group. Retired drinks (anything
 * with alcohol, including Kombucha, Kefir and Kvass) have no group: no screen lists them.
 */
object DrinkGroups {
    private val byId: Map<Long, DrinkGroup> = buildMap {
        listOf(3L, 4L, 5L, 7L, 8L).forEach { put(it, DrinkGroup.WATER) }
        listOf(1L, 32L, 33L, 34L, 35L, 36L, 37L, 38L).forEach { put(it, DrinkGroup.COFFEE) }
        listOf(2L, 21L, 39L, 40L, 41L, 42L, 43L, 44L, 59L).forEach { put(it, DrinkGroup.TEA) }
        listOf(11L, 12L, 13L, 19L, 23L, 24L, 25L, 27L, 45L, 46L).forEach { put(it, DrinkGroup.MILK) }
        listOf(6L, 9L, 10L, 22L, 56L, 57L).forEach { put(it, DrinkGroup.JUICE) }
        listOf(15L, 28L, 29L).forEach { put(it, DrinkGroup.SOFT_DRINKS) }
    }

    fun of(type: DrinkType): DrinkGroup = if (type.isCustom) DrinkGroup.CUSTOM else byId[type.id] ?: DrinkGroup.OTHER

    /** Every type under its group, groups in display order, names A–Z inside a group. */
    fun group(types: List<DrinkType>): List<Pair<DrinkGroup, List<DrinkType>>> = types
        .groupBy(::of)
        .toSortedMap()
        .map { (group, list) -> group to list.sortedBy { it.name.lowercase() } }
}

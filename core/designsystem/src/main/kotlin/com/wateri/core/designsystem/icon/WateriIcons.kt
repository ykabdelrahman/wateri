package com.wateri.core.designsystem.icon

import androidx.annotation.DrawableRes
import com.wateri.core.designsystem.R

/**
 * Icon keys stored on `Cup.icon` / `DrinkType.icon` → vector drawables (24 dp, 1.8 stroke, round
 * caps, tinted at use). The original app's keys are aliased; unknown keys resolve to `small_water`.
 */
object WateriIcons {
    const val DEFAULT_KEY = "small_water"

    private val drinks: Map<String, Int> = linkedMapOf(
        "small_water" to R.drawable.drink_small_water,
        "large_cup" to R.drawable.drink_large_cup,
        "glass" to R.drawable.drink_glass,
        "bottle" to R.drawable.drink_bottle,
        "mug" to R.drawable.drink_mug,
        "sports" to R.drawable.drink_sports,
        "thermos" to R.drawable.drink_thermos,
        "shot" to R.drawable.drink_shot,
        "pitcher" to R.drawable.drink_pitcher,
        "can" to R.drawable.drink_can,
        "carton" to R.drawable.drink_carton,
        "water" to R.drawable.drink_water,
        "sparkling" to R.drawable.drink_sparkling,
        "coffee" to R.drawable.drink_coffee,
        "espresso" to R.drawable.drink_espresso,
        "tea" to R.drawable.drink_tea,
        "green_tea" to R.drawable.drink_green_tea,
        "juice" to R.drawable.drink_juice,
        "lemonade" to R.drawable.drink_lemonade,
        "smoothie" to R.drawable.drink_smoothie,
        "protein_shake" to R.drawable.drink_protein_shake,
        "milk" to R.drawable.drink_milk,
        "hot_chocolate" to R.drawable.drink_hot_chocolate,
        "coconut" to R.drawable.drink_coconut,
        "iced" to R.drawable.drink_iced,
        "boba" to R.drawable.drink_boba,
        "soda" to R.drawable.drink_soda,
        "energy" to R.drawable.drink_energy,
        "soup" to R.drawable.drink_soup,
        "beer" to R.drawable.drink_beer,
        "wine" to R.drawable.drink_wine,
        "champagne" to R.drawable.drink_champagne,
        "cocktail" to R.drawable.drink_cocktail,
        "liquor" to R.drawable.drink_liquor,
    )

    /**
     * Alcohol icons. Kept so cups and logs from before alcohol was retired still render, but no picker offers them.
     */
    val retiredKeys: Set<String> = setOf("beer", "wine", "champagne", "cocktail", "liquor")

    /** Every drink/cup key a picker offers, in order (vessels first, then drinks); [retiredKeys] are left out. */
    val drinkKeys: List<String> = drinks.keys.filterNot { it in retiredKeys }

    /** Resolves Wateri keys, the original app's `small_*` keys (see [legacyIconAliases]), else the default. */
    @DrawableRes
    fun forKey(key: String?): Int = drinks[canonicalKey(key)] ?: drinks.getValue(DEFAULT_KEY)

    /** The Wateri key [key] maps to, or [DEFAULT_KEY] when nothing matches. */
    fun canonicalKey(key: String?): String = when {
        key == null -> DEFAULT_KEY
        key in drinks -> key
        key in legacyIconAliases -> legacyIconAliases.getValue(key)
        key.removePrefix("small_") in drinks -> key.removePrefix("small_")
        else -> DEFAULT_KEY
    }

    fun isKnown(key: String): Boolean = canonicalKey(key) != DEFAULT_KEY || key == DEFAULT_KEY

    /** Interface glyphs, same stroke family as the drink icons. */
    object Ui {
        val add = R.drawable.ui_add
        val close = R.drawable.ui_close
        val check = R.drawable.ui_check
        val back = R.drawable.ui_back
        val backspace = R.drawable.ui_backspace
        val search = R.drawable.ui_search
        val chevronRight = R.drawable.ui_chevron_right
        val chevronLeft = R.drawable.ui_chevron_left
        val calendar = R.drawable.ui_calendar
        val clock = R.drawable.ui_clock
        val undo = R.drawable.ui_undo
        val trash = R.drawable.ui_trash
    }
}

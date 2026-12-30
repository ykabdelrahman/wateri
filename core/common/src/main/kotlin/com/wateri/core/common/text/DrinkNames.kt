package com.wateri.core.common.text

import android.content.res.Resources
import androidx.annotation.StringRes
import com.wateri.core.common.R

/**
 * Display names of the built-in drinks. The database keeps the English seed names (backups, CSV and the
 * original app's data depend on them), so any drink or cup whose stored name is a seed name is shown in the
 * app language; names the user typed are shown as typed.
 */
object DrinkNames {
    /** The string resource for a built-in drink [name] (any case), or null for a user's own name. */
    @StringRes
    fun resOf(name: String): Int? = BUILT_IN[name.trim().lowercase()]

    fun localized(resources: Resources, name: String): String = resOf(name)?.let(resources::getString) ?: name

    private val BUILT_IN: Map<String, Int> = mapOf(
        "coffee" to R.string.common_drink_coffee,
        "tea" to R.string.common_drink_tea,
        "water" to R.string.common_drink_water,
        "carbonated water" to R.string.common_drink_carbonated_water,
        "coconut water" to R.string.common_drink_coconut_water,
        "juice" to R.string.common_drink_juice,
        "sports drink" to R.string.common_drink_sports_drink,
        "energy drink" to R.string.common_drink_energy_drink,
        "protein shake" to R.string.common_drink_protein_shake,
        "smoothie" to R.string.common_drink_smoothie,
        "milk" to R.string.common_drink_milk,
        "skim milk" to R.string.common_drink_skim_milk,
        "hot chocolate" to R.string.common_drink_hot_chocolate,
        "soup" to R.string.common_drink_soup,
        "soda" to R.string.common_drink_soda,
        "beer" to R.string.common_drink_beer,
        "wine" to R.string.common_drink_wine,
        "liquor" to R.string.common_drink_liquor,
        "goat milk" to R.string.common_drink_goat_milk,
        "kombucha" to R.string.common_drink_kombucha,
        "herbal tea" to R.string.common_drink_herbal_tea,
        "lemonade" to R.string.common_drink_lemonade,
        "soy milk" to R.string.common_drink_soy_milk,
        "yogurt" to R.string.common_drink_yogurt,
        "ayran" to R.string.common_drink_ayran,
        "kefir" to R.string.common_drink_kefir,
        "milkshake" to R.string.common_drink_milkshake,
        "diet soda" to R.string.common_drink_diet_soda,
        "sikhye" to R.string.common_drink_sikhye,
        "kvass" to R.string.common_drink_kvass,
        "honey" to R.string.common_drink_honey,
        "americano coffee" to R.string.common_drink_americano_coffee,
        "espresso" to R.string.common_drink_espresso,
        "latte" to R.string.common_drink_latte,
        "cappuccino" to R.string.common_drink_cappuccino,
        "cold brew" to R.string.common_drink_cold_brew,
        "decaf coffee" to R.string.common_drink_decaf_coffee,
        "mocha" to R.string.common_drink_mocha,
        "black tea" to R.string.common_drink_black_tea,
        "green tea" to R.string.common_drink_green_tea,
        "iced tea" to R.string.common_drink_iced_tea,
        "bubble tea" to R.string.common_drink_bubble_tea,
        "tea latte" to R.string.common_drink_tea_latte,
        "decaf tea" to R.string.common_drink_decaf_tea,
        "almond milk" to R.string.common_drink_almond_milk,
        "oat milk" to R.string.common_drink_oat_milk,
        "rye & ginger" to R.string.common_drink_rye_ginger,
        "whiskey" to R.string.common_drink_whiskey,
        "vodka" to R.string.common_drink_vodka,
        "rum" to R.string.common_drink_rum,
        "pina colada" to R.string.common_drink_pina_colada,
        "manhattan" to R.string.common_drink_manhattan,
        "margarita" to R.string.common_drink_margarita,
        "negroni" to R.string.common_drink_negroni,
        "mojito" to R.string.common_drink_mojito,
        "virgin mojito" to R.string.common_drink_virgin_mojito,
        "arnold palmer" to R.string.common_drink_arnold_palmer,
        "mai tai" to R.string.common_drink_mai_tai,
        "chamomile tea" to R.string.common_drink_chamomile_tea,
    )
}

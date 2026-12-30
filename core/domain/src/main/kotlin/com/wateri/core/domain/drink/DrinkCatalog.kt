package com.wateri.core.domain.drink

import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.VolumeUnit
import kotlin.math.roundToInt

/**
 * The 59 seeded drink types, ported from the original enum `eu2` (names, icon keys, colours, hydration factors,
 * caffeine) in its original order. Ids are the original ordinal + 1 and are stable: backups and default cups
 * reference them, and [byId] relies on `id == index + 1`, so a row is never removed from [SEED].
 *
 * Policy (December 2026, tester feedback):
 * - Everything that contains alcohol is retired ([RETIRED_IDS]): beer, wine, spirits and cocktails, and the
 *   fermented drinks with trace alcohol. The rows stay (ids, names and icons still render old history), but they
 *   are seeded archived and inactive and no picker offers them ([pickable]).
 * - No drink counts for more than its volume: the original factors above 1.0 (milk 1.2, goat milk 1.5 …) are kept
 *   in [SEED] for reference and capped to [HydrationFactor.MAX] when the type is built. Reduced factors stay.
 * - [DEFAULT_ACTIVE_IDS] are active out of the box: Coffee … Soda plus Lemonade (Beer's old place).
 */
object DrinkCatalog {
    const val COFFEE_ID = 1L
    const val TEA_ID = 2L
    const val WATER_ID = 3L
    const val SMOOTHIE_ID = 10L
    const val ENERGY_DRINK_ID = 8L
    const val LEMONADE_ID = 22L

    /** Alcoholic drinks: Beer, Wine, Liquor, Rye & Ginger, Whiskey … Mojito, Mai Tai (retired in database v4). */
    val ALCOHOLIC_IDS: Set<Long> = setOf(16L, 17L, 18L, 47L, 48L, 49L, 50L, 51L, 52L, 53L, 54L, 55L, 58L)

    /**
     * Fermented drinks with trace alcohol (often 0.5–2 %): Kombucha, Kefir, Kvass (retired in database v5, owner
     * request "remove anything with alcohol"). Ayran and Yogurt (lactic fermentation only) and Sikhye (malt
     * saccharification, no yeast) contain no alcohol and stay.
     */
    val TRACE_ALCOHOL_IDS: Set<Long> = setOf(20L, 26L, 30L)

    /** Every drink that contains alcohol. Never offered again. */
    val RETIRED_IDS: Set<Long> = ALCOHOLIC_IDS + TRACE_ALCOHOL_IDS

    /** Active on a fresh install: Coffee … Soda (ids 1–15) and Lemonade. */
    val DEFAULT_ACTIVE_IDS: Set<Long> = (1L..15L).toSet() + LEMONADE_ID

    val DEFAULT_ACTIVE_COUNT: Int = DEFAULT_ACTIVE_IDS.size

    /** Every seeded type, retired ones included, ordered by id (= orderIndex + 1). */
    val all: List<DrinkType> by lazy { SEED.mapIndexed(::toDrinkType) }

    val defaultActive: List<DrinkType> get() = all.filter { it.isActive }

    /** A seeded type that is no longer offered anywhere (custom drinks are never retired). */
    fun isRetired(type: DrinkType): Boolean = !type.isCustom && type.id in RETIRED_IDS

    /** Types a picker may show: not archived, not retired. */
    fun pickable(types: List<DrinkType>): List<DrinkType> = types.filterNot { it.isArchived || isRetired(it) }

    fun byId(id: Long): DrinkType? = all.getOrNull((id - 1).toInt())?.takeIf { it.id == id }

    fun byName(name: String): DrinkType? = all.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }

    /** The original stores caffeine in mg per US fl oz; convert to mg/100 ml, one decimal. */
    internal fun caffeinePer100ml(mgPerOunce: Double): Double =
        (mgPerOunce * 100.0 / VolumeUnit.US_OZ.millilitersPerUnit * 10.0).roundToInt() / 10.0

    private fun toDrinkType(index: Int, seed: Seed) = DrinkType(
        id = index + 1L,
        name = seed.name,
        icon = seed.icon,
        colorHex = seed.colorHex,
        hydrationFactor = HydrationFactor(seed.factor).capped(),
        caffeineMgPer100ml = seed.caffeinePer100ml ?: caffeinePer100ml(seed.caffeinePerOz),
        isActive = index + 1L in DEFAULT_ACTIVE_IDS,
        orderIndex = index,
        isCustom = false,
        isArchived = index + 1L in RETIRED_IDS,
    )

    private class Seed(
        val name: String,
        val icon: String,
        val colorHex: String,
        val factor: Double,
        val caffeinePerOz: Double = 0.0,
        val caffeinePer100ml: Double? = null,
    )

    // name, icon, colour, factor, caffeine mg/oz: values from the original unless commented. Factors above 1.0 are
    // the original's and are capped when the type is built (see the class KDoc).
    private val SEED = listOf(
        Seed("Coffee", "small_coffee", "#483521", 0.9, 11.875),
        Seed("Tea", "small_tea", "#e8a626", 1.0, 3.5),
        // Original icon key is "water"; the cup icon set uses "small_water" for the same glass.
        Seed("Water", "small_water", "#3498db", 1.0),
        Seed("Carbonated Water", "small_carbonated", "#3498db", 1.0),
        Seed("Coconut Water", "small_coconut", "#a6714e", 1.2),
        Seed("Juice", "small_juice", "#ff8400", 1.0),
        Seed("Sports Drink", "small_sports", "#0fd835", 1.2),
        // The original ships 0 caffeine for energy drinks; 32 mg/100 ml is the typical label value.
        Seed("Energy Drink", "small_energy", "#0fb0d8", 1.0, caffeinePer100ml = 32.0),
        Seed("Protein Shake", "small_protein", "#909090", 1.0),
        Seed("Smoothie", "small_smoothie", "#4fa84b", 1.0),
        Seed("Milk", "small_milk", "#bebebe", 1.2),
        Seed("Skim Milk", "small_milk", "#a8bac0", 1.1),
        Seed("Hot Chocolate", "small_hotchocolate", "#5d3d31", 1.0),
        Seed("Soup", "small_soup", "#9d966f", 1.0),
        Seed("Soda", "small_soda", "#271705", 1.0, 2.75),
        Seed("Beer", "small_beer", "#e0a811", 0.9),
        Seed("Wine", "small_wine", "#b60808", 0.8),
        Seed("Liquor", "small_liquor", "#a25400", 0.5),
        Seed("Goat Milk", "small_goat_milk", "#B7B59A", 1.5),
        Seed("Kombucha", "small_kombucha", "#A45D32", 1.2, 1.5),
        Seed("Herbal Tea", "small_herbal_tea", "#A4C99A", 1.1),
        Seed("Lemonade", "small_lemonade", "#F0C83C", 1.0),
        Seed("Soy Milk", "small_soy_milk", "#DCC8AA", 1.1),
        Seed("Yogurt", "small_yogurt", "#FFD079", 1.2),
        Seed("Ayran", "small_ayran", "#C8D2DC", 1.2),
        Seed("Kefir", "small_kefir", "#D2DCD2", 1.2),
        Seed("Milkshake", "small_milkshake", "#F0BEAA", 0.9),
        Seed("Diet Soda", "small_diet_soda", "#8CAABE", 1.0, 2.96),
        Seed("Sikhye", "small_sikhye", "#DCB478", 1.0),
        Seed("Kvass", "small_kvass", "#F0A028", 1.0),
        Seed("Honey", "small_honey", "#F0A028", 1.0),
        Seed("Americano Coffee", "small_americano_coffee", "#50372D", 0.9, 9.46),
        Seed("Espresso", "small_espresso", "#2D1E19", 0.8, 62.7),
        Seed("Latte", "small_latte", "#B48C6E", 1.0, 7.39),
        Seed("Cappuccino", "small_cappuccino", "#BE9678", 0.9, 7.39),
        Seed("Cold Brew", "small_cold_brew", "#3C2823", 0.9, 24.55),
        Seed("Decaf Coffee", "small_decaf_coffee", "#644B3C", 1.0, 0.59),
        Seed("Mocha", "small_mocha", "#5F3C32", 0.9, 6.51),
        Seed("Black Tea", "small_black_tea", "#463223", 1.0, 5.91),
        Seed("Green Tea", "small_green_tea", "#6EAA32", 1.0, 2.96),
        Seed("Iced Tea", "small_iced_tea", "#A07846", 1.0, 3.55),
        Seed("Bubble Tea", "small_bubble_tea", "#B48C78", 0.9, 4.44),
        Seed("Tea Latte", "small_tea_latte", "#C8AA8C", 1.0, 2.96),
        Seed("Decaf Tea", "small_decaf_tea", "#826E50", 1.0, 0.59),
        Seed("Almond Milk", "small_almond_milk", "#DCC8AA", 1.0),
        Seed("Oat Milk", "small_oat_milk", "#D7BE96", 1.1),
        Seed("Rye & Ginger", "small_rye_ginger", "#FFD079", 1.0),
        Seed("Whiskey", "small_whiskey", "#965F32", 0.7),
        Seed("Vodka", "small_vodka", "#50A7FF", 0.6),
        Seed("Rum", "small_rum", "#644128", 0.6),
        Seed("Pina Colada", "small_pina_colada", "#F0DCAA", 0.7),
        Seed("Manhattan", "small_manhattan", "#781E1E", 0.6),
        Seed("Margarita", "small_margarita", "#A0C85A", 0.7),
        Seed("Negroni", "small_negroni", "#B42828", 0.6),
        Seed("Mojito", "small_mojito", "#5AB478", 0.7),
        Seed("Virgin Mojito", "small_virgin_mojito", "#78D28C", 1.0),
        Seed("Arnold Palmer", "small_arnold_palmer", "#B48250", 1.0, 1.77),
        Seed("Mai Tai", "small_mai_tai", "#F07846", 0.7),
        Seed("Chamomile Tea", "small_chamomile_tea", "#43A047", 1.0),
    )
}

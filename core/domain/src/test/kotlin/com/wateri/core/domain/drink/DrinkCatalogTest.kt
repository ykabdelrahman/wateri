package com.wateri.core.domain.drink

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DrinkCatalogTest {
    private fun type(name: String) = requireNotNull(DrinkCatalog.byName(name)) { "missing $name" }

    @Test
    fun `ships 59 types with unique ids names and sequential order`() {
        val all = DrinkCatalog.all
        assertThat(all).hasSize(59)
        assertThat(all.map { it.id }).containsExactlyElementsIn((1L..59L).toList()).inOrder()
        assertThat(all.map { it.name.lowercase() }.toSet()).hasSize(59)
        assertThat(all.map { it.orderIndex }).isEqualTo((0..58).toList())
        assertThat(all.none { it.isCustom }).isTrue()
    }

    @Test
    fun `well known ids are stable`() {
        assertThat(DrinkCatalog.byId(DrinkCatalog.WATER_ID)?.name).isEqualTo("Water")
        assertThat(DrinkCatalog.byId(DrinkCatalog.COFFEE_ID)?.name).isEqualTo("Coffee")
        assertThat(DrinkCatalog.byId(DrinkCatalog.TEA_ID)?.name).isEqualTo("Tea")
        assertThat(DrinkCatalog.byId(DrinkCatalog.SMOOTHIE_ID)?.name).isEqualTo("Smoothie")
        assertThat(DrinkCatalog.byId(DrinkCatalog.ENERGY_DRINK_ID)?.name).isEqualTo("Energy Drink")
        assertThat(DrinkCatalog.byId(0)).isNull()
        assertThat(DrinkCatalog.byId(60)).isNull()
    }

    @Test
    fun `reduced factors keep the original values`() {
        val expected = mapOf(
            "Water" to 1.0, "Tea" to 1.0, "Coffee" to 0.9, "Juice" to 1.0, "Espresso" to 0.8,
            "Energy Drink" to 1.0, "Soda" to 1.0, "Milkshake" to 0.9, "Beer" to 0.9, "Liquor" to 0.5,
        )
        expected.forEach { (name, factor) -> assertThat(type(name).hydrationFactor.value).isEqualTo(factor) }
    }

    @Test
    fun `no drink counts for more than its volume`() {
        listOf("Milk", "Goat Milk", "Sports Drink", "Coconut Water", "Kombucha", "Oat Milk").forEach {
            assertThat(type(it).hydrationFactor.value).isEqualTo(1.0)
        }
        DrinkCatalog.all.forEach {
            assertThat(it.hydrationFactor.value).isIn(com.google.common.collect.Range.closed(0.5, 1.0))
        }
    }

    @Test
    fun `everything with alcohol is retired but keeps its ids`() {
        val retired = DrinkCatalog.all.filter { it.id in DrinkCatalog.RETIRED_IDS }.map { it.name }
        assertThat(retired).containsExactly(
            "Beer", "Wine", "Liquor", "Kombucha", "Kefir", "Kvass", "Rye & Ginger", "Whiskey", "Vodka", "Rum",
            "Pina Colada", "Manhattan", "Margarita", "Negroni", "Mojito", "Mai Tai",
        ).inOrder()
        val trace = DrinkCatalog.TRACE_ALCOHOL_IDS.map { DrinkCatalog.byId(it)?.name }
        assertThat(trace).containsExactly("Kombucha", "Kefir", "Kvass")
        assertThat(DrinkCatalog.RETIRED_IDS).isEqualTo(DrinkCatalog.ALCOHOLIC_IDS + DrinkCatalog.TRACE_ALCOHOL_IDS)
        val pickableNames = DrinkCatalog.pickable(DrinkCatalog.all).map { it.name }
        assertThat(pickableNames).containsAtLeast("Ayran", "Yogurt", "Sikhye", "Virgin Mojito", "Arnold Palmer")
        DrinkCatalog.all.filter(DrinkCatalog::isRetired).forEach {
            assertThat(it.isArchived).isTrue()
            assertThat(it.isActive).isFalse()
        }
        assertThat(DrinkCatalog.byId(16)?.name).isEqualTo("Beer")
        assertThat(DrinkCatalog.byId(59)?.name).isEqualTo("Chamomile Tea")
        assertThat(DrinkCatalog.pickable(DrinkCatalog.all)).hasSize(43)
        assertThat(DrinkCatalog.pickable(DrinkCatalog.all).none { it.id in DrinkCatalog.RETIRED_IDS }).isTrue()
    }

    @Test
    fun `custom drinks are never retired`() {
        val custom = DrinkCatalog.byId(16)!!.copy(isCustom = true, isArchived = false)
        assertThat(DrinkCatalog.isRetired(custom)).isFalse()
        assertThat(DrinkCatalog.pickable(listOf(custom))).containsExactly(custom)
    }

    @Test
    fun `caffeine per 100 ml for caffeinated drinks`() {
        assertThat(type("Coffee").caffeineMgPer100ml).isWithin(0.5).of(40.0)
        assertThat(type("Espresso").caffeineMgPer100ml).isWithin(0.5).of(212.0)
        assertThat(type("Black Tea").caffeineMgPer100ml).isWithin(0.5).of(20.0)
        assertThat(type("Energy Drink").caffeineMgPer100ml).isEqualTo(32.0)
        assertThat(type("Decaf Coffee").caffeineMgPer100ml).isWithin(0.5).of(2.0)
        assertThat(type("Water").caffeineMgPer100ml).isEqualTo(0.0)
        assertThat(type("Milk").caffeineMgPer100ml).isEqualTo(0.0)
    }

    @Test
    fun `default active set is Coffee through Soda plus Lemonade`() {
        assertThat(DrinkCatalog.defaultActive.map { it.name }).containsExactly(
            "Coffee", "Tea", "Water", "Carbonated Water", "Coconut Water", "Juice", "Sports Drink", "Energy Drink",
            "Protein Shake", "Smoothie", "Milk", "Skim Milk", "Hot Chocolate", "Soup", "Soda", "Lemonade",
        ).inOrder()
        assertThat(DrinkCatalog.defaultActive).hasSize(DrinkCatalog.DEFAULT_ACTIVE_COUNT)
    }

    @Test
    fun `colours are hex and icons use the small_ keys`() {
        DrinkCatalog.all.forEach {
            assertThat(it.colorHex).matches("#[0-9A-Fa-f]{6}")
            assertThat(it.icon).startsWith("small_")
        }
    }

    @Test
    fun `byName ignores case and whitespace`() {
        assertThat(DrinkCatalog.byName("  green tea ")?.name).isEqualTo("Green Tea")
        assertThat(DrinkCatalog.byName("Unknown")).isNull()
    }
}

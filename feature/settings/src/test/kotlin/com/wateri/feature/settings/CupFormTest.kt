package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.settings.cups.CupForm
import com.wateri.feature.settings.cups.CupFormError
import org.junit.Test

class CupFormTest {
    private val water = DrinkCatalog.byId(DrinkCatalog.WATER_ID)!!
    private val coffee = DrinkCatalog.byId(DrinkCatalog.COFFEE_ID)!!

    @Test
    fun `a new cup is a valid 250 ml glass of the type`() {
        val form = CupForm.new(water, VolumeUnit.ML)
        assertThat(form.errors(VolumeUnit.ML)).isEmpty()
        assertThat(form.volume(VolumeUnit.ML)!!.value).isEqualTo(250.0)
    }

    @Test
    fun `blank name and empty amount are both reported`() {
        val form = CupForm.new(water, VolumeUnit.ML).copy(name = "  ", digits = "")
        assertThat(form.errors(VolumeUnit.ML))
            .containsExactly(CupFormError.NAME_REQUIRED, CupFormError.AMOUNT_REQUIRED)
    }

    @Test
    fun `more than five litres is too large, in ounces too`() {
        assertThat(CupForm.new(water, VolumeUnit.ML).copy(digits = "5001").errors(VolumeUnit.ML))
            .containsExactly(CupFormError.AMOUNT_TOO_LARGE)
        // 170 US oz = 5,027 ml.
        assertThat(CupForm.new(water, VolumeUnit.US_OZ).copy(digits = "170").errors(VolumeUnit.US_OZ))
            .containsExactly(CupFormError.AMOUNT_TOO_LARGE)
        assertThat(CupForm.new(water, VolumeUnit.US_OZ).copy(digits = "169").errors(VolumeUnit.US_OZ)).isEmpty()
    }

    @Test
    fun `changing the type follows its factor, name, icon and colour while untouched`() {
        val form = CupForm.new(water, VolumeUnit.ML).withType(water, coffee)
        assertThat(form.factor).isEqualTo(0.9)
        assertThat(form.name).isEqualTo("Coffee")
        assertThat(form.icon).isEqualTo(coffee.icon)
        assertThat(form.colorHex).isEqualTo(coffee.colorHex)
    }

    @Test
    fun `changing the type keeps a custom name, icon and colour`() {
        val custom = CupForm.new(water, VolumeUnit.ML).copy(name = "Big bottle", icon = "bottle", colorHex = "#ff0000")
        val form = custom.withType(water, coffee)
        assertThat(form.factor).isEqualTo(0.9)
        assertThat(form.name).isEqualTo("Big bottle")
        assertThat(form.icon).isEqualTo("bottle")
        assertThat(form.colorHex).isEqualTo("#ff0000")
    }
}

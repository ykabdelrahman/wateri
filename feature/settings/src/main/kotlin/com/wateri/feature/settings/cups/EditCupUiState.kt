package com.wateri.feature.settings.cups

import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.unit.VolumeUnit

/**
 * Edit Cup. [errors] appear only after a save attempt ([showErrors]); [done] tells the screen to close
 * after a save or delete.
 */
data class EditCupUiState(
    val loading: Boolean = true,
    val isNew: Boolean = true,
    val form: CupForm? = null,
    val padUnit: VolumeUnit = VolumeUnit.ML,
    val drinkTypes: List<DrinkType> = emptyList(),
    val canDelete: Boolean = false,
    val showErrors: Boolean = false,
    val done: Boolean = false,
) {
    val errors: Set<CupFormError> get() = form?.errors(padUnit).orEmpty()
    val drinkType: DrinkType? get() = drinkTypes.firstOrNull { it.id == form?.drinkTypeId }

    /** Seeded types carry a researched factor; only the user's own types may change it. */
    val factorEditable: Boolean get() = drinkType?.isCustom == true
}

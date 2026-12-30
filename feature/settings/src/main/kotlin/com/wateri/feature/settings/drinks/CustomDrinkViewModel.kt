package com.wateri.feature.settings.drinks

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.settings.component.VolumeEntry
import com.wateri.feature.settings.navigation.CustomDrinkRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * A custom drink being added ([isNew]) or edited. [nameTaken] blocks a name another visible drink already has
 * (CSV import matches drinks by name). [canDelete] is false for a new drink and for the last active drink, so the
 * log sheet is never empty. [unit] is the user's volume unit for the factor example.
 */
data class CustomDrinkUiState(
    val loading: Boolean = true,
    val isNew: Boolean = true,
    val name: String = "",
    val icon: String = Cup.DEFAULT_ICON,
    val colorHex: String = Cup.DEFAULT_COLOR_HEX,
    val factor: Double = 1.0,
    val unit: VolumeUnit = VolumeUnit.ML,
    val nameTaken: Boolean = false,
    val canDelete: Boolean = false,
    val done: Boolean = false,
) {
    val canSave: Boolean get() = !loading && name.isNotBlank() && !nameTaken
}

/**
 * Add a custom drink ([CustomDrinkRoute.NEW]; it joins the active drinks at the end of the log sheet) or edit /
 * delete one. Deleting archives the drink when logs or cups still point at it; their history keeps its name.
 */
@HiltViewModel
class CustomDrinkViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val drinkTypes: DrinkTypeRepository,
    private val profiles: ProfileRepository,
) : ViewModel() {
    private val drinkId: Long = savedStateHandle.get<Long>(CustomDrinkRoute.DRINK_TYPE_ID) ?: CustomDrinkRoute.NEW
    private val state = MutableStateFlow(CustomDrinkUiState(isNew = drinkId == CustomDrinkRoute.NEW))
    val uiState: StateFlow<CustomDrinkUiState> = state.asStateFlow()
    private var existing: DrinkType? = null
    private var otherNames: Set<String> = emptySet()

    init {
        viewModelScope.launch {
            val unit = VolumeEntry.padUnit(profiles.get().volumeUnit)
            val all = drinkTypes.observeAll().first().filterNot { it.isArchived }
            val type = all.firstOrNull { it.id == drinkId && it.isCustom }
            if (drinkId != CustomDrinkRoute.NEW && type == null) {
                // Deleted meanwhile, or not a custom drink: nothing to edit.
                state.update { it.copy(done = true) }
                return@launch
            }
            existing = type
            otherNames = all.filterNot { it.id == type?.id }.map { it.name.trim().lowercase() }.toSet()
            val onlyActive = all.count { it.isActive } <= 1 && type?.isActive == true
            state.value = CustomDrinkUiState(
                loading = false,
                isNew = type == null,
                name = type?.name.orEmpty(),
                icon = type?.icon ?: Cup.DEFAULT_ICON,
                colorHex = type?.colorHex ?: Cup.DEFAULT_COLOR_HEX,
                factor = (type?.hydrationFactor?.value ?: 1.0).coerceIn(FACTOR_MIN, FACTOR_MAX),
                unit = unit,
                canDelete = type != null && !onlyActive,
            )
        }
    }

    fun setName(name: String) = state.update {
        val trimmed = name.take(MAX_NAME)
        it.copy(name = trimmed, nameTaken = trimmed.trim().lowercase() in otherNames)
    }

    fun setIcon(key: String) = state.update { it.copy(icon = key) }

    fun setColor(hex: String) = state.update { it.copy(colorHex = hex) }

    fun setFactor(factor: Double) = state.update { it.copy(factor = factor.coerceIn(FACTOR_MIN, FACTOR_MAX)) }

    fun save() {
        val form = state.value
        if (!form.canSave) return
        viewModelScope.launch {
            val current = existing
            if (current != null) {
                drinkTypes.upsert(
                    current.copy(
                        name = form.name.trim(),
                        icon = form.icon,
                        colorHex = form.colorHex,
                        hydrationFactor = HydrationFactor(form.factor),
                    ),
                )
            } else {
                val lastActive = drinkTypes.observeAll().first().filter { it.isActive }.maxOfOrNull { it.orderIndex }
                drinkTypes.upsert(
                    DrinkType(
                        id = 0,
                        name = form.name.trim(),
                        icon = form.icon,
                        colorHex = form.colorHex,
                        hydrationFactor = HydrationFactor(form.factor),
                        caffeineMgPer100ml = 0.0,
                        isActive = true,
                        orderIndex = (lastActive ?: -1) + 1,
                        isCustom = true,
                    ),
                )
            }
            state.update { it.copy(done = true) }
        }
    }

    /** After the confirmation dialog. */
    fun delete() {
        val current = existing ?: return
        if (!state.value.canDelete) return
        viewModelScope.launch {
            drinkTypes.removeCustom(current.id)
            state.update { it.copy(done = true) }
        }
    }

    companion object {
        const val MAX_NAME = 24

        /** No drink counts for more than its volume (see [HydrationFactor.CUSTOM_RANGE]). */
        val FACTOR_MIN = HydrationFactor.CUSTOM_RANGE.start
        val FACTOR_MAX = HydrationFactor.CUSTOM_RANGE.endInclusive
    }
}

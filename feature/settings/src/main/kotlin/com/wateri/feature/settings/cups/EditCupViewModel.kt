package com.wateri.feature.settings.cups

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.feature.settings.component.VolumeEntry
import com.wateri.feature.settings.navigation.EditCupRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Edit or add one cup ([EditCupRoute.cupId] = [EditCupRoute.NEW] adds). Saves through [CupRepository]. */
@HiltViewModel
class EditCupViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val cups: CupRepository,
    private val drinkTypes: DrinkTypeRepository,
    private val profiles: ProfileRepository,
) : ViewModel() {
    private val cupId: Long = savedStateHandle.get<Long>(EditCupRoute.CUP_ID) ?: EditCupRoute.NEW
    private val state = MutableStateFlow(EditCupUiState(isNew = cupId == EditCupRoute.NEW))
    val uiState: StateFlow<EditCupUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            val pad = VolumeEntry.padUnit(profiles.get().volumeUnit)
            val active = cups.getActive()
            val cup = if (cupId == EditCupRoute.NEW) null else cups.get(cupId)
            // Deleted (archived) custom drinks are not offered, except the one this cup already uses; retired
            // (alcoholic) drinks never are.
            val types = drinkTypes.observeAll().first()
                .filter { (!it.isArchived || it.id == cup?.drinkTypeId) && !DrinkCatalog.isRetired(it) }
            val water = types.firstOrNull { it.id == DrinkCatalog.WATER_ID } ?: types.first()
            state.value = EditCupUiState(
                loading = false,
                isNew = cup == null,
                form = cup?.let { CupForm.of(it, pad) } ?: CupForm.new(water, pad),
                padUnit = pad,
                drinkTypes = types.sortedWith(compareByDescending<DrinkType> { it.isActive }.thenBy { it.orderIndex }),
                canDelete = cup != null && active.size > 1,
            )
        }
    }

    fun setName(name: String) = edit { it.copy(name = name.take(CupForm.MAX_NAME)) }

    fun setDrinkType(id: Long) {
        val next = state.value.drinkTypes.firstOrNull { it.id == id } ?: return
        val previous = state.value.drinkType
        edit { it.withType(previous, next) }
    }

    fun setFactor(factor: Double) {
        if (state.value.factorEditable) edit { it.copy(factor = factor.coerceIn(FACTOR_MIN, FACTOR_MAX)) }
    }

    fun setAmount(amount: Int) = edit { it.copy(digits = amount.coerceAtLeast(0).toString()) }

    fun setIcon(key: String) = edit { it.copy(icon = key) }

    fun setColor(hex: String) = edit { it.copy(colorHex = hex) }

    /** Saves when valid; otherwise reveals the errors and stays. */
    fun save() {
        val current = state.value
        val form = current.form ?: return
        if (current.errors.isNotEmpty()) {
            state.update { it.copy(showErrors = true) }
            return
        }
        viewModelScope.launch {
            val existing = cups.getActive()
            val order =
                existing.firstOrNull { it.id == cupId }?.orderIndex
                    ?: ((existing.maxOfOrNull { it.orderIndex } ?: -1) + 1)
            cups.upsert(form.toCup(if (current.isNew) EditCupRoute.NEW else cupId, order, current.padUnit))
            state.update { it.copy(done = true) }
        }
    }

    fun delete() {
        if (!state.value.canDelete) return
        viewModelScope.launch {
            cups.archive(cupId)
            state.update { it.copy(done = true) }
        }
    }

    private fun edit(transform: (CupForm) -> CupForm) = state.update { s -> s.copy(form = s.form?.let(transform)) }

    companion object {
        /** No drink counts for more than its volume (see [HydrationFactor.CUSTOM_RANGE]). */
        val FACTOR_MIN = HydrationFactor.CUSTOM_RANGE.start
        val FACTOR_MAX = HydrationFactor.CUSTOM_RANGE.endInclusive
    }
}

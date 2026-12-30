package com.wateri.feature.settings.drinks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.unit.VolumeUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * [active] in log-sheet order; [catalogue] is every type grouped, active ones ticked. Archived and retired
 * (alcoholic) drinks are hidden. [unit] is for the "Why drinks count differently" example.
 */
data class DrinkTypesUiState(
    val loading: Boolean = true,
    val active: List<DrinkType> = emptyList(),
    val catalogue: List<Pair<DrinkGroup, List<DrinkType>>> = emptyList(),
    val unit: VolumeUnit = VolumeUnit.ML,
)

/** Other Drinks: which types the log sheet offers and in what order. */
@HiltViewModel
class DrinkTypesViewModel @Inject constructor(
    private val drinkTypes: DrinkTypeRepository,
    profiles: ProfileRepository,
) : ViewModel() {
    val uiState: StateFlow<DrinkTypesUiState> = combine(drinkTypes.observeAll(), profiles.observe()) { rows, profile ->
        val all = DrinkCatalog.pickable(rows)
        DrinkTypesUiState(
            loading = false,
            active = all.filter { it.isActive }.sortedBy { it.orderIndex },
            catalogue = DrinkGroups.group(all),
            unit = profile.volumeUnit,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DrinkTypesUiState())

    /** Keeps at least one active type, so the log sheet is never empty. */
    fun setActive(id: Long, active: Boolean) {
        if (!active && uiState.value.active.singleOrNull()?.id == id) return
        viewModelScope.launch {
            if (active) {
                // Newly activated types go to the end of the active list.
                val last = uiState.value.active.maxOfOrNull { it.orderIndex } ?: -1
                drinkTypes.get(id)?.let { drinkTypes.upsert(it.copy(isActive = true, orderIndex = last + 1)) }
            } else {
                drinkTypes.setActive(id, false)
            }
        }
    }

    fun reorder(idsInOrder: List<Long>) {
        if (idsInOrder == uiState.value.active.map { it.id }) return
        viewModelScope.launch { drinkTypes.reorder(idsInOrder) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

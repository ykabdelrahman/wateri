package com.wateri.feature.settings.cups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.unit.VolumeUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CupsUiState(
    val loading: Boolean = true,
    val cups: List<Cup> = emptyList(),
    val unit: VolumeUnit = VolumeUnit.ML,
)

/** My Cups: the ordered list; dragging persists the new order (the first three are notification buttons). */
@HiltViewModel
class CupsViewModel @Inject constructor(private val cups: CupRepository, profiles: ProfileRepository) : ViewModel() {
    val uiState: StateFlow<CupsUiState> = combine(cups.observeActive(), profiles.observe()) { list, profile ->
        CupsUiState(loading = false, cups = list, unit = profile.volumeUnit)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), CupsUiState())

    fun reorder(idsInOrder: List<Long>) {
        if (idsInOrder == uiState.value.cups.map { it.id }) return
        viewModelScope.launch { cups.reorder(idsInOrder) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

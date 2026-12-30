package com.wateri.feature.log

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.common.text.DisplayNames
import com.wateri.core.designsystem.component.NumberPadKey
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.usecase.ArchiveDrinkLogUseCase
import com.wateri.core.domain.usecase.EditDrinkLogUseCase
import com.wateri.core.domain.usecase.LogDrinkRequest
import com.wateri.core.domain.usecase.LogDrinkUseCase
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkType
import com.wateri.feature.log.navigation.EditDrinkLogRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Backs both the "Other Drinks" sheet ([LogMode.NEW]) and the edit-log route ([LogMode.EDIT], when the
 * nav arguments carry [EditDrinkLogRoute.LOG_ID]). The drink list follows the active drink types live.
 */
@HiltViewModel
class LogViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    drinkTypes: DrinkTypeRepository,
    private val logs: DrinkLogRepository,
    private val profiles: ProfileRepository,
    private val logDrink: LogDrinkUseCase,
    private val editLog: EditDrinkLogUseCase,
    private val archiveLog: ArchiveDrinkLogUseCase,
    private val clock: Clock,
    private val names: DisplayNames,
) : ViewModel() {
    private val editId: Long? = savedStateHandle.get<Long>(EditDrinkLogRoute.LOG_ID)
    private val form = MutableStateFlow(LogUiState(mode = if (editId == null) LogMode.NEW else LogMode.EDIT))
    private var editing: DrinkLog? = null
    private var timeEdited = false

    val uiState: StateFlow<LogUiState> = combine(form, drinkTypes.observeActive()) { state, active ->
        val selected = state.selected
        val all = if (selected != null && active.none { it.id == selected.id }) listOf(selected) + active else active
        val query = state.query.trim()
        state.copy(drinks = all.filter { it.name.contains(query, true) || names.drink(it.name).contains(query, true) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), form.value)

    init {
        viewModelScope.launch {
            val padUnit = AmountInput.padUnit(profiles.get().volumeUnit)
            val now = ZonedDateTime.now(clock)
            val base = form.value.copy(padUnit = padUnit, today = now.toLocalDate())
            form.value = if (editId == null) {
                val active = drinkTypes.observeActive().first()
                base.copy(
                    loading = false,
                    selected = active.firstOrNull { it.id == DrinkCatalog.WATER_ID } ?: active.firstOrNull(),
                    digits = AmountInput.defaultDigits(padUnit),
                    date = now.toLocalDate(),
                    time = now.toLocalTime(),
                )
            } else {
                loadForEdit(editId, base, drinkTypes)
            }
        }
    }

    private suspend fun loadForEdit(id: Long, base: LogUiState, drinkTypes: DrinkTypeRepository): LogUiState {
        val log = logs.get(id)?.takeUnless { it.isArchived } ?: return base.copy(loading = false, notFound = true)
        editing = log
        val at = log.loggedAt.atZone(clock.zone)
        return base.copy(
            loading = false,
            selected = drinkTypes.get(log.drinkTypeId) ?: typeFromLog(log),
            editTypeId = log.drinkTypeId,
            editFactor = log.hydrationFactor,
            digits = AmountInput.digitsFor(log.volume, base.padUnit),
            date = at.toLocalDate(),
            time = at.toLocalTime(),
        )
    }

    fun onQueryChange(query: String) = form.update { it.copy(query = query) }

    fun onToggleSearch() = form.update { it.copy(searchOpen = !it.searchOpen, query = "") }

    fun onSelect(type: DrinkType) = form.update { it.copy(selected = type, searchOpen = false, query = "") }

    fun onPreset(amount: Int) = form.update {
        val digits = amount.toString()
        if (amount > 0 && digits.length <= AmountInput.maxDigits(it.padUnit)) {
            it.copy(digits = digits, replaceOnType = true)
        } else {
            it
        }
    }

    fun onKey(key: NumberPadKey) = form.update {
        // Typing over the suggested glass starts a fresh amount. Backspace still removes one digit.
        val base = if (it.replaceOnType && key != NumberPadKey.Backspace) "" else it.digits
        it.copy(digits = AmountInput.applyKey(base, key, it.padUnit), replaceOnType = false)
    }

    fun onDateChange(date: LocalDate) = onDateTimeChange(date, null)

    fun onTimeChange(time: LocalTime) = onDateTimeChange(null, time)

    /** Pickers never produce a future log: see [LogTimeClamp]. */
    private fun onDateTimeChange(date: LocalDate?, time: LocalTime?) {
        timeEdited = true
        val now = LocalDateTime.now(clock)
        form.update {
            val (day, at) = LogTimeClamp.clamp(date ?: it.date, time ?: it.time, now)
            it.copy(date = day, time = at, today = now.toLocalDate())
        }
    }

    fun onSubmit() {
        val state = uiState.value
        val type = state.selected ?: return
        val amount = state.amount ?: return
        if (!state.canSubmit) return
        form.update { it.copy(saving = true) }
        viewModelScope.launch {
            val outcome = runCatching {
                val original = editing
                if (original == null) {
                    val at = if (timeEdited) chosenInstant(state) else null
                    val result = logDrink(LogDrinkRequest.fromDrinkType(type, amount, loggedAt = at))
                    LogOutcome.Added(result.newAchievements.map { it.name })
                } else {
                    // Keeping the type keeps the log's cup snapshot (name, colour, factor).
                    editLog(original.id, amount, chosenInstant(state), newDrinkTypeId = type.id)
                    LogOutcome.Saved
                }
            }.getOrNull()
            form.update { it.copy(saving = false, outcome = outcome) }
        }
    }

    fun onDelete() {
        val original = editing ?: return
        form.update { it.copy(saving = true) }
        viewModelScope.launch {
            runCatching { archiveLog(original.id) }
            form.update { it.copy(saving = false, outcome = LogOutcome.Deleted) }
        }
    }

    /** A chosen time later than now (today, future clock time) is clamped to now. */
    private fun chosenInstant(state: LogUiState): Instant {
        val chosen = state.date.atTime(state.time).atZone(clock.zone).toInstant()
        return minOf(chosen, clock.instant())
    }

    /** A stand-in drink type built from the log's snapshot, for logs whose type was removed. */
    private fun typeFromLog(log: DrinkLog): DrinkType = DrinkType(
        id = log.drinkTypeId,
        name = log.cupName,
        icon = log.cupIcon,
        colorHex = log.cupColorHex,
        hydrationFactor = log.hydrationFactor,
        caffeineMgPer100ml = 0.0,
        isActive = false,
        orderIndex = Int.MAX_VALUE,
        isCustom = false,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

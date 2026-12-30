package com.wateri.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.time.CurrentDay
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.domain.usecase.ObserveHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/**
 * History tab: the selected period (D/W/M/Y), which one of it ([Selection.anchor], null = the one containing
 * today, so it follows the day rollover), and the drink filter. Re-queries [ObserveHistoryUseCase] on any change.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeHistory: ObserveHistoryUseCase,
    profiles: ProfileRepository,
    settings: SettingsRepository,
    drinkTypes: DrinkTypeRepository,
    private val clock: Clock,
    dispatchers: DispatcherProvider,
) : ViewModel() {
    private val selection = MutableStateFlow(Selection())
    private val today = MutableStateFlow<LocalDate?>(null)

    val uiState: StateFlow<HistoryUiState> = profiles.observe()
        .flatMapLatest { profile ->
            val appSettings = settings.observe()
                .map {
                    it.weekStart to it.firstUseAt?.let { at -> DayWindow.dayOf(at, profile.dayStartAt, clock.zone) }
                }
                .distinctUntilChanged()
            combine(CurrentDay.flow(clock, profile.dayStartAt), selection, appSettings, ::Triple)
                .flatMapLatest { (day, picked, prefs) ->
                    val (start, firstUseDay) = prefs
                    today.value = day
                    val range = picked.period.rangeOf(picked.anchor ?: day, start)
                    combine(observeHistory(range), drinkTypes.observeAll()) { summary, types ->
                        HistoryMapper.map(
                            summary,
                            HistoryInputs(
                                picked.period,
                                picked.filter,
                                types,
                                profile,
                                day,
                                clock.instant(),
                                clock.zone,
                                firstUseDay,
                            ),
                        )
                    }
                }
        }
        // A year of logs is grouped and summed here (use case and mapper): keep it off the main thread.
        .flowOn(dispatchers.default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), HistoryUiState())

    fun onPeriodSelected(period: HistoryPeriod) = selection.update { it.copy(period = period) }

    fun onPrevious() = step(-1)

    fun onNext() = step(1)

    /** Back to the period containing today. */
    fun onShowCurrent() = selection.update { it.copy(anchor = null) }

    fun onFilterSelected(typeId: Long?) = selection.update { it.copy(filter = typeId) }

    private fun step(steps: Long) {
        val current = today.value ?: return
        selection.update { picked ->
            val moved = picked.period.shift(picked.anchor ?: current, steps)
            // Never step into the future; reaching today's period follows "today" (and its rollover) again.
            picked.copy(anchor = moved.takeIf { it.isBefore(current) })
        }
    }

    private data class Selection(
        val period: HistoryPeriod = HistoryPeriod.DAY,
        val anchor: LocalDate? = null,
        val filter: Long? = null,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

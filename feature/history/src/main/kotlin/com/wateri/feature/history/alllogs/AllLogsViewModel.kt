package com.wateri.feature.history.alllogs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.domain.hydration.DayGoal
import com.wateri.core.domain.hydration.HydrationMath
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.time.DayWindow
import com.wateri.core.domain.usecase.EvaluateAchievementsUseCase
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkType
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.history.LogItem
import com.wateri.feature.history.LogItems
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

/** Every logged drink, newest day first, each day with its total and the goal that applied that day. */
data class AllLogsUiState(
    val isLoading: Boolean = true,
    val unit: VolumeUnit = VolumeUnit.ML,
    val today: LocalDate = LocalDate.MIN,
    val days: List<LogDay> = emptyList(),
)

data class LogDay(val date: LocalDate, val total: Milliliters, val goal: Milliliters, val logs: List<LogItem>)

@HiltViewModel
class AllLogsViewModel @Inject constructor(
    logs: DrinkLogRepository,
    profiles: ProfileRepository,
    drinkTypes: DrinkTypeRepository,
    private val clock: Clock,
    dispatchers: DispatcherProvider,
) : ViewModel() {
    val uiState: StateFlow<AllLogsUiState> = combine(
        logs.observeLogsBetween(Instant.EPOCH, EvaluateAchievementsUseCase.ALL_TIME_END),
        profiles.observe(),
        drinkTypes.observeAll(),
    ) { all, profile, types -> map(all, profile, types) }
        .flowOn(dispatchers.default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), AllLogsUiState())

    private fun map(all: List<DrinkLog>, profile: Profile, types: List<DrinkType>): AllLogsUiState {
        val zone = clock.zone
        val typesById = types.associateBy { it.id }
        val days = all.filterNot { it.isArchived }
            .groupBy { DayWindow.dayOf(it.loggedAt, profile.dayStartAt, zone) }
            .toSortedMap(compareByDescending { it })
            .map { (date, dayLogs) ->
                val goal = DayGoal.of(dayLogs, profile.goal)
                LogDay(
                    date = date,
                    total = HydrationMath.total(dayLogs),
                    goal = goal,
                    logs = dayLogs.sortedByDescending { it.loggedAt }.map { LogItems.of(it, typesById, goal, zone) },
                )
            }
        return AllLogsUiState(
            isLoading = false,
            unit = profile.volumeUnit,
            today = DayWindow.dayOf(clock.instant(), profile.dayStartAt, zone),
            days = days,
        )
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

package com.wateri.core.domain.usecase

import com.wateri.core.domain.hydration.DailyProgress
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.time.CurrentDay
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/** Today's total / percent / remaining / logs; follows goal changes and rolls over at `dayStartAt`. */
class ObserveTodayProgressUseCase @Inject constructor(
    private val logs: DrinkLogRepository,
    private val profiles: ProfileRepository,
    private val clock: Clock,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<DailyProgress> = profiles.observe()
        .map { it.goal to it.dayStartAt }
        .distinctUntilChanged()
        .flatMapLatest { (goal, dayStartAt) ->
            CurrentDay.flow(clock, dayStartAt).flatMapLatest { day ->
                logs.observeLogsForDay(day).map { DailyProgress.of(it, goal) }
            }
        }
}

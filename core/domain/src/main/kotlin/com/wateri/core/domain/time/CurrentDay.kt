package com.wateri.core.domain.time

import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive

/** Emits the current app day now and again whenever a new day starts at [dayStartAt]. */
object CurrentDay {
    private const val MIN_RECHECK_MS = 1_000L

    fun flow(clock: Clock, dayStartAt: LocalTime): Flow<LocalDate> = flow {
        while (currentCoroutineContext().isActive) {
            val now = clock.instant()
            emit(DayWindow.dayOf(now, dayStartAt, clock.zone))
            val untilNext = Duration.between(now, DayWindow.nextStart(now, dayStartAt, clock.zone)).toMillis()
            delay(untilNext.coerceAtLeast(MIN_RECHECK_MS))
        }
    }.distinctUntilChanged()
}

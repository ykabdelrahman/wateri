package com.wateri.feature.home

import com.wateri.core.designsystem.text.CountsAs
import com.wateri.core.domain.hydration.DailyProgress
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.roundToInt

/**
 * One row of today's log list in the grid layout. [hydrated] is what counted toward the goal (volume × factor);
 * [goalPercent] = this drink's share of the goal.
 */
data class GridLog(
    val id: Long,
    val name: String,
    val icon: String,
    val colorHex: String,
    val volume: Milliliters,
    val hydrated: Milliliters,
    val time: LocalTime,
    val goalPercent: Int,
)

/** The grid layout's extra content: every active cup as a tile, and today's drinks newest first. */
data class HomeGridState(val cups: List<Cup> = emptyList(), val logs: List<GridLog> = emptyList()) {
    /** A cup or one of today's drinks counts for something other than its volume: offer the explanation. */
    val anyCountsDifferently: Boolean
        get() = cups.any { it.hydrationFactor.differsFromVolume } ||
            logs.any { CountsAs.differs(it.volume, it.hydrated) }
}

/** Pure mapping for [HomeLayout.GRID][com.wateri.core.model.appearance.HomeLayout.GRID]. */
object HomeGridMapper {
    fun map(progress: DailyProgress, cups: List<Cup>, zone: ZoneId): HomeGridState = HomeGridState(
        cups = cups.filterNot { it.isArchived }.sortedBy { it.orderIndex },
        logs = progress.logs
            .filterNot { it.isArchived }
            .sortedWith(compareByDescending<DrinkLog> { it.loggedAt }.thenByDescending { it.id })
            .map { log ->
                GridLog(
                    id = log.id,
                    name = log.cupName,
                    icon = log.cupIcon,
                    colorHex = log.cupColorHex,
                    volume = log.volume,
                    hydrated = log.hydrated,
                    time = log.loggedAt.atZone(zone).toLocalTime(),
                    goalPercent = if (progress.goal.value >
                        0.0
                    ) {
                        (log.hydrated / progress.goal * 100).roundToInt()
                    } else {
                        0
                    },
                )
            },
    )
}

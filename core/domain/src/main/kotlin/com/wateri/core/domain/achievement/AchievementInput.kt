package com.wateri.core.domain.achievement

import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Everything [AchievementEvaluator] needs. [logs] = full history (archived entries are ignored).
 * [goal] = current goal, used for days whose logs recorded none (`DrinkLog.goalAtLog`).
 * [firstUseDate] = when the user started (`AppSettings.firstUseAt`); null falls back to the oldest log's day.
 * [progressShared] is true once the user shared their progress (an external UI event).
 */
data class AchievementInput(
    val logs: List<DrinkLog>,
    val goal: Milliliters,
    val today: LocalDate,
    val dayStartAt: LocalTime,
    val zone: ZoneId,
    val cups: List<Cup> = emptyList(),
    val firstUseDate: LocalDate? = null,
    val progressShared: Boolean = false,
    val alreadyUnlocked: Set<AchievementId> = emptySet(),
)

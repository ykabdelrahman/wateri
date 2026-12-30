package com.wateri.feature.achievements

import com.wateri.core.domain.hydration.DailyProgress
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.unit.VolumeUnit
import java.time.ZoneId

/** Pure stored achievements + today's progress → [AchievementsUiState]. */
internal object AchievementsMapper {
    fun map(
        stored: List<Achievement>,
        today: DailyProgress,
        unit: VolumeUnit,
        tab: AchievementsTab,
        selected: AchievementId?,
        zone: ZoneId,
    ): AchievementsUiState {
        val byId = stored.associateBy { it.id }
        val badges = AchievementId.entries.associateWith { id ->
            val achievement = byId[id]
            val unlockedOn = achievement?.unlockedAt?.atZone(zone)?.toLocalDate()
            if (id == AchievementId.DAILY_GOAL) {
                BadgeUi(id, unlockedOn, (today.percent / 100.0).coerceIn(0.0, 1.0).toFloat(), today.isGoalReached)
            } else {
                val progress = if (unlockedOn != null) 1f else achievement?.progress ?: 0f
                BadgeUi(id, unlockedOn, progress, lit = unlockedOn != null)
            }
        }
        val groups = AchievementSection.entries.map { section ->
            BadgeGroup(section, section.ids.map(badges::getValue))
        }.let { all ->
            if (tab == AchievementsTab.ALL) {
                all
            } else {
                all.map { group -> group.copy(badges = group.badges.filter { it.isUnlocked }) }
                    .filter { it.badges.isNotEmpty() }
            }
        }
        return AchievementsUiState(
            isLoading = false,
            tab = tab,
            groups = groups,
            unlockedCount = badges.values.count { it.isUnlocked },
            today = TodayProgress(today.total, today.goal, unit),
            selected = selected?.let(badges::getValue),
        )
    }
}

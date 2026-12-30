package com.wateri.feature.achievements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.hydration.DailyProgress
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.achievements.component.AchievementSheetBody
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

private val Earned = Instant.parse("2026-10-20T18:45:00Z")

private val Stored = AchievementId.entries.map { id ->
    when (id) {
        AchievementId.FIRST_DRINK, AchievementId.OTHER_DRINK, AchievementId.PERFECT_WEEK, AchievementId.BARREL_1 ->
            Achievement(id, unlockedAt = Earned, progress = 1f)

        AchievementId.BARREL_5 -> Achievement(id, progress = 0.42f)

        AchievementId.GOAL_DAYS_30 -> Achievement(id, progress = 0.3f)

        AchievementId.ANNIVERSARY_1 -> Achievement(id, progress = 0.6f)

        else -> Achievement(id, progress = 0.08f)
    }
}

private fun previewState(tab: AchievementsTab, selected: AchievementId? = null) = AchievementsMapper.map(
    stored = Stored,
    today = DailyProgress(Milliliters(920.0), Milliliters(2_700.0), 34.0, Milliliters(1_780.0), emptyList()),
    unit = VolumeUnit.ML,
    tab = tab,
    selected = selected,
    zone = ZoneOffset.UTC,
)

@ThemePreviews
@Composable
private fun AchievementsAllPreview() = WateriTheme {
    AchievementsContent(previewState(AchievementsTab.ALL), AchievementsActions())
}

@Preview(name = "Achieved", widthDp = 360, heightDp = 720)
@Composable
private fun AchievementsAchievedPreview() =
    WateriTheme { AchievementsContent(previewState(AchievementsTab.ACHIEVED), AchievementsActions()) }

@ThemePreviews
@Composable
private fun AchievementSheetPreview() = WateriTheme {
    val state = previewState(AchievementsTab.ALL, AchievementId.PERFECT_WEEK)
    Box(Modifier.background(WateriTheme.colors.background)) {
        AchievementSheetBody(state.selected!!, AchievementFormats(Locale.US), onShare = { _, _ -> })
    }
}

package com.wateri.feature.home

import androidx.compose.runtime.Composable
import com.wateri.core.designsystem.component.PreviewSurface
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.home.component.CelebrationBody
import java.time.LocalTime

private val previewState = HomeUiState(
    loading = false,
    total = Milliliters(920.0),
    goal = Milliliters(2_700.0),
    remaining = Milliliters(1_780.0),
    progress = 0.34f,
    percent = 34,
    bands = listOf(FillBand(null, 0.54f), FillBand("#4fa84b", 0.46f)),
    cups = DefaultCups.all,
)

@ThemePreviews
@Composable
private fun HomeCharacterPreview() = WateriTheme {
    HomeContent(previewState, tiltDegrees = { 0f }, actions = HomeActions())
}

@ThemePreviews
@Composable
private fun HomeRingPreview() = WateriTheme {
    HomeContent(
        previewState.copy(layout = HomeLayout.RING),
        tiltDegrees = { 0f },
        actions = HomeActions(),
    )
}

@ThemePreviews
@Composable
private fun CelebrationPreview() = PreviewSurface {
    CelebrationBody(AchievementId.FIRST_DRINK, onShare = {}, onDismiss = {})
}

@ThemePreviews
@Composable
private fun HomeGridPreview() = WateriTheme {
    val logs = listOf(
        GridLog(3, "Coffee", "coffee", "#483521", Milliliters(250.0), Milliliters(225.0), LocalTime.of(20, 5), 8),
        GridLog(2, "Smoothie", "smoothie", "#4fa84b", Milliliters(420.0), Milliliters(420.0), LocalTime.of(18, 45), 16),
        GridLog(1, "Water", "small_water", "#3498db", Milliliters(500.0), Milliliters(500.0), LocalTime.of(9, 30), 19),
    )
    HomeContent(
        previewState.copy(layout = HomeLayout.GRID, grid = HomeGridState(DefaultCups.all, logs)),
        tiltDegrees = { 0f },
        actions = HomeActions(),
    )
}

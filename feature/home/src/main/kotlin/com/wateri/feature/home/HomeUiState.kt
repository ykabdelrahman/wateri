package com.wateri.feature.home

import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.home.banner.ReminderBanner

/** One colour band of the water, bottom-up. [colorHex] null = the theme's water colour. */
data class FillBand(val colorHex: String?, val fraction: Float)

/** A one-shot snackbar message. [Logged.hydrated] is what counted toward the goal (it differs when factor ≠ 1). */
sealed interface HomeMessage {
    data class Logged(val name: String, val volume: Milliliters, val hydrated: Milliliters = volume) : HomeMessage

    data class Undone(val name: String, val volume: Milliliters) : HomeMessage

    data object NothingToUndo : HomeMessage
}

/**
 * Today's hydration as the home screen shows it. [progress] is clamped to 0..1 for the visuals;
 * [percent] is not (overachieving shows "120 %"). [celebration] queues achievements to celebrate.
 * [cups] feeds the quick-add tray (first four); [grid] holds all cups and today's logs for the grid layout.
 * [tiltEnabled] is the Water fill tilt setting, and only for the Character layout (the only one that tilts). It is
 * false until the settings load, so the loading state never registers the accelerometer.
 */
data class HomeUiState(
    val loading: Boolean = true,
    val layout: HomeLayout = HomeLayout.CHARACTER,
    val character: CharacterId = CharacterId.DEFAULT,
    val unit: VolumeUnit = VolumeUnit.ML,
    val total: Milliliters = Milliliters.ZERO,
    val goal: Milliliters = Milliliters.ZERO,
    val remaining: Milliliters = Milliliters.ZERO,
    val progress: Float = 0f,
    val percent: Int = 0,
    val bands: List<FillBand> = emptyList(),
    val cups: List<Cup> = emptyList(),
    val grid: HomeGridState = HomeGridState(),
    val showCalendar: Boolean = true,
    val tiltEnabled: Boolean = false,
    val shakeToUndo: Boolean = false,
    val celebration: List<AchievementId> = emptyList(),
    val message: HomeMessage? = null,
    val reminderBanner: ReminderBanner? = null,
) {
    val isGoalReached: Boolean get() = goal.value > 0.0 && total >= goal

    companion object {
        /** The quick-add tray shows at most four cups at once. */
        const val MAX_PICKER_CUPS = 4
    }
}

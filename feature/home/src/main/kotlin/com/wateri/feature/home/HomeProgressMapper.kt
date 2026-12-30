package com.wateri.feature.home

import com.wateri.core.domain.hydration.DailyProgress
import com.wateri.core.domain.hydration.DrinkBands
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.profile.Profile
import kotlin.math.roundToInt

/** Pure mapping from domain progress + settings to what the home screen draws. */
object HomeProgressMapper {
    fun map(progress: DailyProgress, settings: AppSettings, profile: Profile, cups: List<Cup>): HomeUiState =
        HomeUiState(
            loading = false,
            layout = settings.homeLayout,
            character = profile.characterId,
            unit = profile.volumeUnit,
            total = progress.total,
            goal = progress.goal,
            remaining = progress.remaining,
            progress = (progress.percent / 100.0).toFloat().coerceIn(0f, 1f),
            percent = progress.percent.roundToInt(),
            bands = bands(progress.logs, settings),
            cups = cups.sortedBy { it.orderIndex }.take(HomeUiState.MAX_PICKER_CUPS),
            showCalendar = settings.showCalendar,
            // Only the Character layout draws tilted water, so the accelerometer is not used for Ring or Grid.
            tiltEnabled = settings.waterFillTilt && settings.homeLayout == HomeLayout.CHARACTER,
            shakeToUndo = settings.shakeToUndo,
        )

    /** Colour bands bottom-up; the rule lives in `DrinkBands` (shared with the widgets). */
    fun bands(logs: List<DrinkLog>, settings: AppSettings): List<FillBand> =
        DrinkBands.of(logs, settings).map { FillBand(it.colorHex, it.fraction) }
}

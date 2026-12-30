package com.wateri.feature.widgets.state

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.DrinkPalette
import com.wateri.core.domain.hydration.DailyProgress
import com.wateri.core.domain.hydration.DrinkBands
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.drink.Cup
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.profile.Profile
import java.util.Locale
import kotlin.math.roundToInt

/** Pure mapping from today's progress + settings + profile + cups to what the widgets draw. */
object WidgetStateMapper {
    /** The cup widget shows at most four buttons (two on the 2×2 size). */
    const val MAX_CUPS = 4

    fun map(
        progress: DailyProgress,
        settings: AppSettings,
        profile: Profile,
        cups: List<Cup>,
        locale: Locale = Locale.getDefault(),
    ): WidgetState {
        val unit = profile.volumeUnit
        val theme = WidgetTheme.of(settings.themeId, settings.darkMode)
        val water = theme.light.water
        return WidgetState(
            total = VolumeFormatter.format(progress.total, unit, locale),
            goal = VolumeFormatter.format(progress.goal, unit, locale),
            remaining = VolumeFormatter.format(progress.remaining, unit, locale),
            percent = progress.percent.roundToInt(),
            progress = (progress.percent / 100.0).toFloat().coerceIn(0f, 1f),
            goalReached = progress.isGoalReached,
            bands = bands(progress.logs, settings, water),
            cups = cups.filterNot { it.isArchived }.sortedBy { it.orderIndex }.take(MAX_CUPS).map { cup ->
                WidgetCup(
                    id = cup.id,
                    name = cup.name,
                    volume = VolumeFormatter.format(cup.volume, unit, locale),
                    icon = WateriIcons.canonicalKey(cup.icon),
                    tallWater = cup.volume.value >= 450,
                    color = DrinkPalette.parseHex(cup.colorHex).toArgb(),
                )
            },
            character = profile.characterId,
            theme = theme,
        )
    }

    /** Colour bands bottom-up; the rule lives in `DrinkBands` (shared with the home screen). Null colour = [water]. */
    fun bands(logs: List<DrinkLog>, settings: AppSettings, water: Int): List<WidgetBand> =
        DrinkBands.of(logs, settings).map { band ->
            WidgetBand(band.colorHex?.let { colorOf(it, water) } ?: water, band.fraction)
        }

    private fun colorOf(hex: String, water: Int): Int = DrinkPalette.parseHex(hex, fallback = Color(water)).toArgb()
}

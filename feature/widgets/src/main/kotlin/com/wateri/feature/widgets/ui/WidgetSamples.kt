package com.wateri.feature.widgets.ui

import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.appearance.DarkMode
import com.wateri.core.model.appearance.ThemeId
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.widgets.state.WidgetBand
import com.wateri.feature.widgets.state.WidgetCup
import com.wateri.feature.widgets.state.WidgetState
import com.wateri.feature.widgets.state.WidgetTheme
import java.util.Locale

/** Sample data for the widget picker's generated previews (Android 15+). */
object WidgetSamples {
    fun state(locale: Locale = Locale.US): WidgetState {
        fun volume(ml: Int) = VolumeFormatter.format(Milliliters(ml.toDouble()), VolumeUnit.ML, locale)

        val theme = WidgetTheme.of(ThemeId.DEFAULT, DarkMode.SYSTEM)
        val water = theme.light.water
        return WidgetState(
            total = volume(918),
            goal = volume(2700),
            remaining = volume(1782),
            percent = 34,
            progress = 0.34f,
            goalReached = false,
            bands = listOf(WidgetBand(water, 0.7f), WidgetBand(0xFF4CAF50.toInt(), 0.3f)),
            cups = listOf(
                WidgetCup(1, "Water", volume(250), "small_water", water),
                WidgetCup(2, "Tea", volume(180), "tea", 0xFFF5A623.toInt()),
                WidgetCup(3, "Bottle", volume(500), "bottle", water),
                WidgetCup(4, "Smoothie", volume(420), "smoothie", 0xFF4CAF50.toInt()),
            ),
            character = CharacterId.DEFAULT,
            theme = theme,
        )
    }
}

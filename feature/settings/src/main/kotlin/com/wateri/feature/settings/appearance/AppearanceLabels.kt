package com.wateri.feature.settings.appearance

import androidx.annotation.StringRes
import com.wateri.core.model.appearance.DarkMode
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.feature.settings.R
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/** Labels for appearance values shared by the home rows and the appearance screens. */
internal object AppearanceLabels {
    @StringRes
    fun layout(layout: HomeLayout): Int = when (layout) {
        HomeLayout.CHARACTER -> R.string.settings_layout_character
        HomeLayout.RING -> R.string.settings_layout_ring
        HomeLayout.GRID -> R.string.settings_layout_grid
    }

    @StringRes
    fun darkMode(mode: DarkMode): Int = when (mode) {
        DarkMode.SYSTEM -> R.string.settings_dark_system
        DarkMode.LIGHT -> R.string.settings_dark_light
        DarkMode.DARK -> R.string.settings_dark_dark
    }

    fun dayName(day: DayOfWeek, locale: Locale = Locale.getDefault()): String =
        day.getDisplayName(TextStyle.FULL, locale)
}

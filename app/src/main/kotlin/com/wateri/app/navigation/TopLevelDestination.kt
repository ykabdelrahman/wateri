package com.wateri.app.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.wateri.R
import com.wateri.feature.achievements.navigation.AchievementsRoute
import com.wateri.feature.history.navigation.HistoryRoute
import com.wateri.feature.home.navigation.HomeRoute
import com.wateri.feature.settings.navigation.SettingsRoute
import kotlinx.serialization.Serializable

/** Debug builds only: showcase of every design-system token, component and visual (Settings › Advanced). */
@Serializable
data object DesignGalleryRoute

/** The four tabs shown in the bottom bar or navigation rail. */
enum class TopLevelDestination(val route: Any, @param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    HOME(HomeRoute, R.string.tab_home, R.drawable.ic_tab_home),
    HISTORY(HistoryRoute, R.string.tab_history, R.drawable.ic_tab_history),
    ACHIEVEMENTS(AchievementsRoute, R.string.tab_achievements, R.drawable.ic_tab_achievements),
    SETTINGS(SettingsRoute, R.string.tab_settings, R.drawable.ic_tab_settings),
}

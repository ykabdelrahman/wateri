package com.wateri.feature.home.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wateri.feature.home.HomeScreen
import kotlinx.serialization.Serializable

/** The Home tab. */
@Serializable
data object HomeRoute {
    /**
     * Saved-state key on Home's back-stack entry: put an `ArrayList<String>` of `AchievementId` names here
     * (e.g. after Other Drinks) and Home celebrates them when it is shown again.
     */
    const val UNLOCKED_ACHIEVEMENTS = "home.unlockedAchievements"

    /**
     * Saved-state key for a drink logged outside Home (e.g. a launcher shortcut): an `ArrayList<String>` of
     * `[name, millilitres]`. Home shows its "Logged … · Undo" snackbar for it.
     */
    const val LOGGED_ELSEWHERE = "home.loggedElsewhere"
}

/**
 * [onEditLog] opens a log from the grid layout's list (wire it to `EditDrinkLogRoute`). [onReady] runs when Home is
 * composed with today's data rather than its loading state.
 */
fun NavGraphBuilder.homeScreen(
    onReady: () -> Unit,
    onOpenOtherDrinks: () -> Unit,
    onEditLog: (Long) -> Unit,
    onOpenCharacters: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenCups: () -> Unit,
) {
    composable<HomeRoute> { entry ->
        HomeScreen(
            onReady = onReady,
            onOpenOtherDrinks = onOpenOtherDrinks,
            onEditLog = onEditLog,
            onOpenCharacters = onOpenCharacters,
            onOpenReminders = onOpenReminders,
            onOpenCups = onOpenCups,
            results = entry.savedStateHandle,
        )
    }
}

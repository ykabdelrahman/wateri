package com.wateri.feature.history.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wateri.feature.history.HistoryScreen
import com.wateri.feature.history.alllogs.AllLogsScreen
import kotlinx.serialization.Serializable

/** The History tab. */
@Serializable
data object HistoryRoute

/** Every log, grouped by day (opened from "View all" on the Day tab). */
@Serializable
data object AllLogsRoute

/**
 * Registers [HistoryRoute] and [AllLogsRoute]. `:app` supplies navigation: [onLogDrink] opens the log sheet
 * (S4's `OtherDrinksRoute`), [onEditLog] opens `EditDrinkLogRoute(id)`, [onOpenAllLogs] navigates to
 * [AllLogsRoute] and [onBack] pops it.
 */
fun NavGraphBuilder.historyScreen(
    onLogDrink: () -> Unit,
    onEditLog: (Long) -> Unit,
    onOpenAllLogs: () -> Unit,
    onBack: () -> Unit,
) {
    composable<HistoryRoute> {
        HistoryScreen(onLogDrink = onLogDrink, onEditLog = onEditLog, onViewAllLogs = onOpenAllLogs)
    }
    composable<AllLogsRoute> { AllLogsScreen(onBack = onBack, onEditLog = onEditLog) }
}

package com.wateri.feature.log.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wateri.feature.log.LogOutcome
import com.wateri.feature.log.LogScreen
import kotlinx.serialization.Serializable

/** "Other Drinks": pick any active drink type, type an amount, set date/time, Add. */
@Serializable
data object OtherDrinksRoute

/** Edit or delete an existing log (History opens this with the log's id). */
@Serializable
data class EditDrinkLogRoute(val logId: Long) {
    companion object {
        /** Saved-state key of [logId] (the property name, as typed navigation stores it). */
        const val LOG_ID = "logId"
    }
}

/** Registers both log routes as full-screen sheets that rise from the bottom. */
fun NavGraphBuilder.logScreens(onClose: () -> Unit, onOutcome: (LogOutcome) -> Unit) {
    composable<OtherDrinksRoute>(
        enterTransition = sheetEnter,
        exitTransition = sheetExit,
        popExitTransition = sheetExit,
    ) {
        LogScreen(onClose = onClose, onOutcome = onOutcome)
    }
    composable<EditDrinkLogRoute>(
        enterTransition = sheetEnter,
        exitTransition = sheetExit,
        popExitTransition = sheetExit,
    ) {
        LogScreen(onClose = onClose, onOutcome = onOutcome)
    }
}

// The design system's drawer curve (WateriMotion.easeDrawer); nav transitions run outside composition.
private val drawer = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

private val sheetEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInVertically(tween(360, easing = drawer)) { it } + fadeIn(tween(160))
}

private val sheetExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutVertically(tween(240, easing = drawer)) { it } + fadeOut(tween(200, delayMillis = 60))
}

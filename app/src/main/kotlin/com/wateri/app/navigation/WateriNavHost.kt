package com.wateri.app.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.wateri.BuildConfig
import com.wateri.core.designsystem.gallery.DesignGallery
import com.wateri.feature.achievements.navigation.achievementsScreen
import com.wateri.feature.history.navigation.AllLogsRoute
import com.wateri.feature.history.navigation.historyScreen
import com.wateri.feature.home.navigation.HomeRoute
import com.wateri.feature.home.navigation.homeScreen
import com.wateri.feature.log.LogOutcome
import com.wateri.feature.log.navigation.EditDrinkLogRoute
import com.wateri.feature.log.navigation.OtherDrinksRoute
import com.wateri.feature.log.navigation.logScreens
import com.wateri.feature.onboarding.navigation.OnboardingRoute
import com.wateri.feature.onboarding.navigation.onboardingScreen
import com.wateri.feature.settings.navigation.CharacterSelectionRoute
import com.wateri.feature.settings.navigation.MyCupsRoute
import com.wateri.feature.settings.navigation.RemindersRoute
import com.wateri.feature.settings.navigation.settingsScreen

/** Root graph. [startDestination] is [OnboardingRoute] until onboarding completes, then [HomeRoute]. */
@Composable
fun WateriNavHost(
    navController: NavHostController,
    startDestination: Any,
    onHomeReady: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { fadeIn(tween(FADE_MS)) },
        // Screens under a rising sheet stay put; everything else cross-fades quickly.
        exitTransition = {
            if (targetState.isSheet()) ExitTransition.KeepUntilTransitionsFinished else fadeOut(tween(FADE_MS))
        },
        popEnterTransition = { if (initialState.isSheet()) EnterTransition.None else fadeIn(tween(FADE_MS)) },
        popExitTransition = { fadeOut(tween(FADE_MS)) },
    ) {
        onboardingScreen(
            onFinished = {
                navController.navigate(HomeRoute) { popUpTo<OnboardingRoute> { inclusive = true } }
            },
        )
        homeScreen(
            onReady = onHomeReady,
            onOpenCharacters = { navController.navigate(CharacterSelectionRoute) },
            onOpenCups = { navController.navigate(MyCupsRoute) },
            onOpenReminders = { navController.navigate(RemindersRoute) },
            onOpenOtherDrinks = { navController.navigate(OtherDrinksRoute) },
            onEditLog = { id -> navController.navigate(EditDrinkLogRoute(id)) },
        )
        logScreens(
            onClose = { navController.popBackStack() },
            onOutcome = { outcome -> navController.finishLog(outcome) },
        )
        historyScreen(
            onLogDrink = { navController.navigate(OtherDrinksRoute) },
            onEditLog = { id -> navController.navigate(EditDrinkLogRoute(id)) },
            onOpenAllLogs = { navController.navigate(AllLogsRoute) },
            onBack = { navController.popBackStack() },
        )
        achievementsScreen()
        settingsScreen(
            inAppUpdates = BuildConfig.IN_APP_UPDATES,
            onNavigate = { navController.navigate(it) },
            onBack = { navController.popBackStack() },
            // The design gallery is a developer tool: reachable (and compiled into the graph) in debug builds only.
            onOpenDesignGallery = if (BuildConfig.DEBUG) {
                { navController.navigate(DesignGalleryRoute) }
            } else {
                null
            },
        )
        if (BuildConfig.DEBUG) {
            composable<DesignGalleryRoute> { DesignGallery(onBack = { navController.popBackStack() }) }
        }
    }
}

/** Closes the log sheet and hands newly unlocked achievements to Home for its celebration sheet. */
private fun NavHostController.finishLog(outcome: LogOutcome) {
    if (outcome is LogOutcome.Added && outcome.newAchievements.isNotEmpty()) {
        runCatching { getBackStackEntry<HomeRoute>() }.getOrNull()
            ?.savedStateHandle
            ?.set(HomeRoute.UNLOCKED_ACHIEVEMENTS, ArrayList(outcome.newAchievements))
    }
    popBackStack()
}

private fun NavBackStackEntry.isSheet(): Boolean =
    destination.hasRoute(OtherDrinksRoute::class) || destination.hasRoute(EditDrinkLogRoute::class)

private const val FADE_MS = 180

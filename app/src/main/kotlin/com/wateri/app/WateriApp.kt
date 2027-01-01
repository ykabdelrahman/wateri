package com.wateri.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wateri.BuildConfig
import com.wateri.app.navigation.TopLevelDestination
import com.wateri.app.navigation.WateriBottomBar
import com.wateri.app.navigation.WateriNavHost
import com.wateri.app.navigation.WateriNavigationRail
import com.wateri.core.designsystem.sound.LocalSoundPlayer
import com.wateri.core.designsystem.sound.WateriSound
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.home.navigation.HomeRoute
import com.wateri.feature.log.navigation.OtherDrinksRoute
import com.wateri.feature.onboarding.navigation.OnboardingRoute
import com.wateri.feature.settings.navigation.UpdateRoute
import com.wateri.feature.settings.update.LaunchUpdatePrompt
import kotlinx.coroutines.flow.first

/**
 * Root composable: scaffold with the tab bar (top-level destinations only) around the navigation graph.
 * [onContentReady] runs once the screen on show is worth looking at: Home has today's data, or it is any other screen.
 */
@Composable
fun WateriApp(
    onboardingCompleted: Boolean,
    modifier: Modifier = Modifier,
    shortcutEvent: ShortcutEvent? = null,
    onShortcutHandled: () -> Unit = {},
    onContentReady: () -> Unit = {},
) {
    val navController = rememberNavController()
    val sounds = LocalSoundPlayer.current
    LaunchedEffect(shortcutEvent) {
        val event = shortcutEvent ?: return@LaunchedEffect
        if (onboardingCompleted) {
            // The adaptive layout can compose the NavHost after this effect starts on a cold launch.
            navController.currentBackStackEntryFlow.first()
            navController.handleShortcut(event)
            if (event is ShortcutEvent.Logged) sounds.play(WateriSound.POUR)
        }
        onShortcutHandled()
    }
    // Decided once: flipping the start destination later would rebuild the graph mid-flow.
    val start: Any = remember { if (onboardingCompleted) HomeRoute else OnboardingRoute }
    val entry by navController.currentBackStackEntryAsState()
    val current = TopLevelDestination.entries.firstOrNull { tab ->
        entry?.destination?.hasRoute(tab.route::class) ==
            true
    }
    var homeReady by remember { mutableStateOf(false) }
    // The entry is null for the first composition only; waiting for it also puts the tab bar in the first frame.
    val ready = entry?.destination?.let { homeReady || !it.hasRoute<HomeRoute>() } == true
    if (ready) SideEffect(onContentReady)
    if (BuildConfig.IN_APP_UPDATES && ready && onboardingCompleted) {
        LaunchUpdatePrompt(showOnHome = current == TopLevelDestination.HOME) {
            navController.navigate(UpdateRoute) { launchSingleTop = true }
        }
    }
    val motion = WateriTheme.motion
    BoxWithConstraints(modifier.fillMaxSize()) {
        val rail = maxWidth >= 840.dp || (maxWidth >= 640.dp && maxWidth > maxHeight)
        val onTab: (TopLevelDestination) -> Unit = { navController.navigateToTab(it) }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = WateriTheme.colors.background,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                // Composed only once the destination is known, so the bar starts in place and slides on later changes.
                if (!rail && entry != null) {
                    AnimatedVisibility(
                        visible = current != null,
                        enter = slideInVertically(motion.standard()) { it },
                        exit = slideOutVertically(motion.fast()) { it },
                    ) {
                        WateriBottomBar(current, onTab)
                    }
                }
            },
        ) { innerPadding ->
            Row(
                Modifier.fillMaxSize().padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            ) {
                val showRail = rail && current != null
                if (showRail) WateriNavigationRail(current, onTab)
                // Keep a single NavHost while resizing, rotating or opening a detail page.
                WateriNavHost(
                    navController,
                    start,
                    onHomeReady = { homeReady = true },
                    modifier = Modifier.weight(1f)
                        .then(if (showRail) Modifier.navigationBarsPadding() else Modifier),
                )
            }
        }
    }
}

/** Shortcuts act only once Home exists (onboarding done); the drink itself is already logged. */
private fun NavHostController.handleShortcut(event: ShortcutEvent) {
    when (event) {
        is ShortcutEvent.Logged -> {
            if (currentDestination?.hasRoute<HomeRoute>() != true) navigateToTab(TopLevelDestination.HOME)
            // Navigation can replace the single-top entry. Send Undo to the active one.
            val home = getBackStackEntry<HomeRoute>()
            home.savedStateHandle[HomeRoute.LOGGED_ELSEWHERE] =
                arrayListOf(event.name, event.volume.value.toString(), event.hydrated.value.toString())
            if (event.unlocked.isNotEmpty()) {
                home.savedStateHandle[HomeRoute.UNLOCKED_ACHIEVEMENTS] = ArrayList(event.unlocked)
            }
        }

        ShortcutEvent.OpenOtherDrinks -> navigate(OtherDrinksRoute) { launchSingleTop = true }
    }
}

private fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo<HomeRoute> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

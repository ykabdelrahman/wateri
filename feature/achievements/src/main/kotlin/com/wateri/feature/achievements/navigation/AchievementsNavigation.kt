package com.wateri.feature.achievements.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.wateri.feature.achievements.AchievementsScreen
import kotlinx.serialization.Serializable

/** The Achievements tab. */
@Serializable
data object AchievementsRoute

fun NavGraphBuilder.achievementsScreen() {
    composable<AchievementsRoute> { AchievementsScreen() }
}

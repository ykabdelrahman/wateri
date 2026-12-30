package com.wateri.feature.achievements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.feature.achievements.share.BadgeSharer

/** Achievements tab wiring: view model state, and the system share sheet for a badge. */
@Composable
fun AchievementsScreen(modifier: Modifier = Modifier, viewModel: AchievementsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    AchievementsContent(
        state = state,
        actions = AchievementsActions(
            onTab = viewModel::onTabSelected,
            onBadge = viewModel::onBadgeSelected,
            onDismissSheet = viewModel::onSheetDismissed,
            onShare = { image, text ->
                BadgeSharer.share(context, image, text)
                viewModel.onShared()
            },
        ),
        modifier = modifier,
    )
}

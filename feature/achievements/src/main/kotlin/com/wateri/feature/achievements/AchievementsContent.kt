package com.wateri.feature.achievements

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.EmptyState
import com.wateri.core.designsystem.component.SegmentedTabs
import com.wateri.core.designsystem.component.TabLayout
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.WaterFillCharacter
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.appearance.CharacterId
import com.wateri.feature.achievements.component.AchievementSheet
import com.wateri.feature.achievements.component.BadgeCell
import com.wateri.feature.achievements.component.BadgeTrack
import com.wateri.feature.achievements.component.DailyGoalRow
import com.wateri.feature.achievements.component.EarnedRow

/** Every user intent on the Achievements tab. */
@Immutable
data class AchievementsActions(
    val onTab: (AchievementsTab) -> Unit = {},
    val onBadge: (AchievementId) -> Unit = {},
    val onDismissSheet: () -> Unit = {},
    val onShare: (image: Bitmap?, text: String) -> Unit = { _, _ -> },
)

/** Stateless Achievements tab: collection grid, earned timeline and badge details. */
@Composable
fun AchievementsContent(state: AchievementsUiState, actions: AchievementsActions, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    val gutter = WateriTheme.spacing.screen
    val formats = rememberAchievementFormats()
    val size = LocalDensity.current.fontScale
    val earned = remember(state.groups) { state.groups.flatMap { it.badges }.sortedByDescending { it.unlockedOn } }
    val overview: @Composable () -> Unit = {
        Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            AchievementsHeader(state)
            SegmentedTabs(
                options = listOf(
                    stringResource(R.string.achievements_tab_all),
                    stringResource(R.string.achievements_tab_achieved),
                ),
                selectedIndex = state.tab.ordinal,
                onSelect = { actions.onTab(AchievementsTab.entries[it]) },
            )
        }
    }
    TabLayout(
        modifier,
        controls = { wide ->
            if (wide) Column(Modifier.padding(horizontal = gutter)) { overview() }
        },
    ) { wide ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(if (size > 1.2f) 130.dp else 98.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = gutter,
                end = gutter,
                top = if (wide) 16.dp else 0.dp,
                bottom = 32.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!wide) {
                item(key = "overview", span = { GridItemSpan(maxLineSpan) }) { overview() }
            }
            // The title and tabs stand alone until the badges are read: "none yet" would be a guess.
            if (state.isLoading) return@LazyVerticalGrid
            if (state.groups.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                    EmptyState(
                        title = stringResource(R.string.achievements_none_title),
                        message = stringResource(R.string.achievements_none_body),
                        companion = CharacterId("animal2"),
                    )
                }
            } else if (state.tab == AchievementsTab.ACHIEVED) {
                items(
                    earned,
                    key = { it.id },
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = { "earned" },
                ) { badge ->
                    EarnedRow(badge, formats) { actions.onBadge(badge.id) }
                }
            } else {
                state.groups.forEach { group ->
                    if (group.section == AchievementSection.DAILY) {
                        item(key = "daily", span = { GridItemSpan(maxLineSpan) }, contentType = "daily") {
                            val badge = group.badges.single()
                            DailyGoalRow(badge, state.today, formats) { actions.onBadge(badge.id) }
                        }
                    } else {
                        item(
                            key = "header-${group.section}",
                            span = { GridItemSpan(maxLineSpan) },
                            contentType = "header",
                        ) {
                            Text(
                                stringResource(group.section.title),
                                style = WateriTheme.typography.titleSmall,
                                color = colors.text,
                                modifier = Modifier.padding(top = 10.dp).semantics { heading() },
                            )
                        }
                        items(group.badges, key = { it.id }, contentType = { "badge" }) { badge ->
                            BadgeCell(badge, formats, onClick = { actions.onBadge(badge.id) })
                        }
                    }
                }
            }
        }
    }
    state.selected?.let { badge ->
        AchievementSheet(badge, formats, onShare = actions.onShare, onDismiss = actions.onDismissSheet)
    }
}

@Composable
private fun AchievementsHeader(state: AchievementsUiState) {
    val colors = WateriTheme.colors
    val level = state.unlockedCount.toFloat() / state.totalCount.coerceAtLeast(1)
    val countLabel = pluralStringResource(
        R.plurals.achievements_count_label,
        state.totalCount,
        state.unlockedCount,
        state.totalCount,
    )
    Row(
        Modifier.fillMaxWidth().heightIn(min = 112.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.achievements_title),
                style = WateriTheme.typography.headline,
                color = colors.text,
                modifier = Modifier.semantics { heading() },
            )
            if (!state.isLoading) {
                Text(
                    stringResource(R.string.achievements_count, state.unlockedCount, state.totalCount),
                    style = WateriTheme.typography.labelSmall,
                    color = colors.textMuted,
                    modifier = Modifier.clearAndSetSemantics { contentDescription = countLabel },
                )
                BadgeTrack(level, Modifier.padding(top = 4.dp))
            }
        }
        WaterFillCharacter(
            0f,
            emptyList(),
            character = CharacterId("relaxed2"),
            modifier = Modifier.fillMaxWidth(0.34f).clearAndSetSemantics {},
        )
    }
}

private val AchievementSection.title: Int
    get() = when (this) {
        AchievementSection.DAILY -> R.string.achievements_section_daily
        AchievementSection.CHALLENGES -> R.string.achievements_section_challenges
        AchievementSection.ANNIVERSARIES -> R.string.achievements_section_anniversaries
        AchievementSection.EXPLORATION -> R.string.achievements_section_exploration
    }

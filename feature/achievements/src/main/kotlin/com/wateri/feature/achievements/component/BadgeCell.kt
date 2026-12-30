package com.wateri.feature.achievements.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.achievement.AchievementBadge
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.component.wateriClickable
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.achievements.AchievementFormats
import com.wateri.feature.achievements.BadgeUi
import com.wateri.feature.achievements.R
import com.wateri.feature.achievements.TodayProgress
import com.wateri.feature.achievements.achievementText
import kotlin.math.roundToInt

/** Grid cell: badge, two-line title, then the earned date or the progress so far. */
@Composable
internal fun BadgeCell(
    badge: BadgeUi,
    formats: AchievementFormats,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WateriTheme.colors
    val title = achievementText(badge.id).title
    // A wall of "0%" reads as failure. The blank line keeps every cell in a row the same height.
    val status = badge.unlockedOn?.format(formats.shortDate)
        ?: if (badge.hasProgress) PercentFormatter.format(badge.progress.toDouble(), formats.locale) else " "
    val description = badgeDescription(badge, title, formats)
    Column(
        modifier
            .wateriClickable(onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
            .border(
                1.dp,
                if (badge.lit) colors.primary.copy(alpha = 0.35f) else colors.divider,
                WateriTheme.shapes.medium,
            )
            .background(colors.card, WateriTheme.shapes.medium)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AchievementBadge(badge.id, unlocked = badge.lit || badge.isUnlocked, progress = badge.progress, size = 74.dp)
        Text(
            title,
            style = WateriTheme.typography.labelSmall,
            color = colors.text,
            textAlign = TextAlign.Center,
            maxLines = if (LocalDensity.current.fontScale > 1.2f) 4 else 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp),
        )
        Text(
            status,
            style = WateriTheme.typography.caption,
            color = if (badge.isUnlocked) colors.primary else colors.textMuted,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** The daily badge as a wide row: today's progress is the point of it. */
@Composable
internal fun EarnedRow(badge: BadgeUi, formats: AchievementFormats, onClick: () -> Unit) {
    val colors = WateriTheme.colors
    val text = achievementText(badge.id)
    WateriCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            Modifier.padding(start = 12.dp, top = 16.dp, end = 12.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AchievementBadge(badge.id, unlocked = true, progress = 1f, size = 76.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text.title, style = WateriTheme.typography.titleSmall, color = colors.text)
                Text(text.description, style = WateriTheme.typography.bodySmall, color = colors.textMuted)
                badge.unlockedOn?.let {
                    Text(it.format(formats.longDate), style = WateriTheme.typography.labelSmall, color = colors.primary)
                }
            }
            Icon(painterResource(WateriIcons.Ui.chevronRight), null, Modifier.size(18.dp), tint = colors.textSubtle)
        }
    }
}

@Composable
internal fun DailyGoalRow(badge: BadgeUi, today: TodayProgress, formats: AchievementFormats, onClick: () -> Unit) {
    val colors = WateriTheme.colors
    val text = achievementText(badge.id)
    val total = VolumeFormatter.format(today.total, today.unit, formats.locale)
    val goal = VolumeFormatter.format(today.goal, today.unit, formats.locale)
    val status = if (badge.lit) {
        stringResource(
            R.string.achievements_today_met,
        )
    } else {
        stringResource(R.string.achievements_today, total, goal)
    }
    WateriCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            Modifier
                .padding(16.dp)
                .clearAndSetSemantics { contentDescription = "${text.title}. $status" },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AchievementBadge(badge.id, unlocked = badge.lit, progress = badge.progress, size = 68.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(text.title, style = WateriTheme.typography.titleSmall, color = colors.text)
                Text(status, style = WateriTheme.typography.bodySmall, color = colors.textMuted)
                BadgeTrack(badge.progress, Modifier.padding(top = 10.dp, end = 8.dp))
            }
            Text(
                PercentFormatter.format(badge.progress.toDouble(), formats.locale),
                style = WateriTheme.typography.numberMedium,
                color = if (badge.lit) colors.primary else colors.text,
            )
        }
    }
}

/** False while the progress would still be shown as 0%. */
internal val BadgeUi.hasProgress: Boolean get() = (progress * 100).roundToInt() > 0

@Composable
internal fun badgeDescription(badge: BadgeUi, title: String, formats: AchievementFormats): String = when {
    badge.unlockedOn != null ->
        stringResource(R.string.achievements_badge_unlocked, title, badge.unlockedOn.format(formats.longDate))

    badge.hasProgress -> stringResource(
        R.string.achievements_badge_locked,
        title,
        PercentFormatter.format(badge.progress.toDouble(), formats.locale),
    )

    else -> stringResource(R.string.achievements_badge_not_started, title)
}

@Composable
internal fun BadgeTrack(fraction: Float, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    Box(modifier.fillMaxWidth().height(7.dp).clip(WateriTheme.shapes.pill).background(colors.track)) {
        Box(
            Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(7.dp)
                .background(if (fraction >= 1f) colors.success else colors.primary, WateriTheme.shapes.pill),
        )
    }
}

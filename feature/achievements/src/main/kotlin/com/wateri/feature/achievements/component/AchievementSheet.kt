package com.wateri.feature.achievements.component

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.PercentFormatter
import com.wateri.core.designsystem.achievement.BadgeStage
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.achievement.AchievementId
import com.wateri.feature.achievements.AchievementFormats
import com.wateri.feature.achievements.BadgeUi
import com.wateri.feature.achievements.R
import com.wateri.feature.achievements.achievementText
import kotlinx.coroutines.launch

/** Badge detail: big badge, title, rule, earned date (Share) or progress so far. */
@Composable
internal fun AchievementSheet(
    badge: BadgeUi,
    formats: AchievementFormats,
    onShare: (image: Bitmap?, text: String) -> Unit,
    onDismiss: () -> Unit,
) {
    WateriBottomSheet(onDismissRequest = onDismiss) {
        SheetHeader(title = stringResource(R.string.achievements_detail), onClose = onDismiss)
        AchievementSheetBody(badge, formats, onShare)
    }
}

@Composable
internal fun AchievementSheetBody(badge: BadgeUi, formats: AchievementFormats, onShare: (Bitmap?, String) -> Unit) {
    val colors = WateriTheme.colors
    val text = achievementText(badge.id)
    val card = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    val isDaily = badge.id == AchievementId.DAILY_GOAL
    val status = when {
        isDaily && badge.unlockedOn != null ->
            stringResource(R.string.achievements_first_achieved_on, badge.unlockedOn.format(formats.longDate))

        badge.unlockedOn != null -> stringResource(
            R.string.achievements_achieved_on,
            badge.unlockedOn.format(formats.longDate),
        )

        !badge.hasProgress -> stringResource(R.string.achievements_not_earned)

        else -> stringResource(
            R.string.achievements_progress,
            PercentFormatter.format(badge.progress.toDouble(), formats.locale),
        )
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        // Everything in this box is recorded so Share can send it as an image.
        Column(
            Modifier
                .fillMaxWidth().padding(horizontal = 16.dp)
                .drawWithContent {
                    card.record { this@drawWithContent.drawContent() }
                    drawLayer(card)
                }
                .clip(WateriTheme.shapes.extraLarge)
                .background(colors.card)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BadgeStage(badge.id, badge.lit || badge.isUnlocked, badge.progress)
            Text(
                text.title,
                style = WateriTheme.typography.title,
                color = colors.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp).semantics { heading() },
            )
            Text(
                text.description,
                style = WateriTheme.typography.body,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
            )
            Text(
                status,
                style = WateriTheme.typography.labelSmall,
                color = colors.primary,
                textAlign = TextAlign.Center,
            )
            if (badge.isUnlocked || badge.lit) {
                Text(
                    stringResource(R.string.achievements_share_brand),
                    style = WateriTheme.typography.titleSmall,
                    color = colors.textMuted,
                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                )
            } else if (badge.hasProgress) {
                BadgeTrack(badge.progress, Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
            }
        }
        if (badge.lit || badge.isUnlocked) {
            val shareText = if (isDaily) {
                stringResource(R.string.achievements_share_daily)
            } else {
                stringResource(R.string.achievements_share_text, text.title)
            }
            PillButton(
                stringResource(R.string.achievements_share),
                onClick = {
                    scope.launch {
                        val image = runCatching { card.toImageBitmap().asAndroidBitmap() }.getOrNull()
                        onShare(image, shareText)
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            )
        } else {
            Box(Modifier.height(24.dp))
        }
    }
}

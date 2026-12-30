package com.wateri.feature.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.achievement.AchievementCopy
import com.wateri.core.designsystem.achievement.BadgeStage
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.component.SecondaryButton
import com.wateri.core.designsystem.component.SheetHeader
import com.wateri.core.designsystem.component.WateriBottomSheet
import com.wateri.core.designsystem.haptics.LocalWateriHaptics
import com.wateri.core.designsystem.sound.LocalSoundPlayer
import com.wateri.core.designsystem.sound.WateriSound
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.ConfettiOverlay
import com.wateri.core.domain.achievement.AchievementRules
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.home.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Badge + confetti sheet for a freshly unlocked achievement (win sound + haptic tick), with a Share button. */
@Composable
internal fun CelebrationSheet(id: AchievementId, onShare: (String) -> Unit, onDismiss: () -> Unit) {
    val sounds = LocalSoundPlayer.current
    val haptics = LocalWateriHaptics.current
    LaunchedEffect(id) {
        sounds.play(WateriSound.WIN)
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
    }
    WateriBottomSheet(onDismissRequest = onDismiss) {
        Box {
            CelebrationBody(id, onShare, onDismiss)
            ConfettiOverlay(trigger = id, modifier = Modifier.matchParentSize())
        }
    }
}

@Composable
internal fun CelebrationBody(id: AchievementId, onShare: (String) -> Unit, onDismiss: () -> Unit) {
    val colors = WateriTheme.colors
    val locale = LocalConfiguration.current.locales[0]
    val text = AchievementCopy.text(id) { barrels ->
        VolumeFormatter.format(Milliliters(barrels * AchievementRules.BARREL_ML), VolumeUnit.L, locale)
    }
    val today = LocalDate.now().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        SheetHeader(title = stringResource(R.string.celebration_subtitle), onClose = onDismiss)
        BadgeStage(id, true, 1f, Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        Column(
            Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text.title,
                style = WateriTheme.typography.headline,
                color = colors.text,
                textAlign = TextAlign.Center,
            )
            Text(
                text.description,
                style = WateriTheme.typography.body,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.celebration_achieved_on, today),
                style = WateriTheme.typography.labelSmall,
                color = colors.primary,
                textAlign = TextAlign.Center,
            )
        }
        val shareText = stringResource(R.string.celebration_share_text, text.title)
        PillButton(
            stringResource(R.string.celebration_done),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        )
        SecondaryButton(
            stringResource(R.string.celebration_share),
            onClick = { onShare(shareText) },
            quiet = true,
        )
    }
}

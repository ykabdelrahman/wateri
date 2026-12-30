package com.wateri.core.designsystem.achievement

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.model.achievement.AchievementId

/** The same badge is displayed on the award, details and exported card. */
@Composable
fun BadgeStage(id: AchievementId, unlocked: Boolean, progress: Float, modifier: Modifier = Modifier) {
    val motion = WateriTheme.motion
    val pop = remember(id) { Animatable(if (motion.reduced || !unlocked) 1f else 0.78f) }
    LaunchedEffect(id) { if (unlocked && !motion.reduced) pop.animateTo(1f, motion.bounceSpring) }
    Lagoon(modifier.fillMaxWidth().height(196.dp).clip(WateriTheme.shapes.large)) {
        AchievementBadge(
            id,
            unlocked,
            progress,
            size = 156.dp,
            modifier = Modifier.align(Alignment.Center).graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
            },
        )
    }
}

package com.wateri.feature.settings.reminders

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.CircleAction
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.feature.settings.R

@Composable
internal fun SettingsSoundSample(sound: ReminderSound, play: Int, onReplay: () -> Unit) {
    val colors = WateriTheme.colors
    val envelope = envelopes[sound]
    WateriCard(Modifier.fillMaxWidth(), contentPadding = 16.dp) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(SoundLabels.text(sound), style = WateriTheme.typography.title, color = colors.text)
                if (envelope != null) Amplitude(envelope, play)
            }
            if (sound == ReminderSound.SILENT) {
                Icon(painterResource(R.drawable.settings_ic_mute), null, Modifier.size(32.dp), tint = colors.textMuted)
            } else {
                CircleAction(
                    R.drawable.settings_ic_play,
                    stringResource(R.string.settings_preview_sound),
                    onReplay,
                    tint = colors.onPrimary,
                    background = colors.primary,
                )
            }
        }
    }
}

@Composable
private fun Amplitude(envelope: Envelope, play: Int) {
    val colors = WateriTheme.colors
    val still = WateriTheme.motion.reduced
    val cursor = remember { Animatable(1f) }
    LaunchedEffect(envelope, play, still) {
        if (still || play == 0) {
            cursor.snapTo(1f)
        } else {
            cursor.snapTo(0f)
            cursor.animateTo(1f, tween(envelope.durationMs, easing = LinearEasing))
        }
    }
    Canvas(Modifier.fillMaxWidth().height(34.dp)) {
        val stride = size.width / envelope.bars.size
        envelope.bars.forEachIndexed { i, height ->
            val x = (i + 0.5f) * stride
            val half = (size.height - stride) * height / 200f
            drawLine(
                if (x < cursor.value * size.width) colors.primary else colors.track,
                Offset(x, center.y - half),
                Offset(x, center.y + half),
                stride * 0.58f,
                StrokeCap.Round,
            )
        }
    }
}

private class Envelope(val durationMs: Int, vararg val bars: Int)

// Peak amplitude of each equal-duration slice of the bundled audio. Square root compresses the range.
private val envelopes = mapOf(
    ReminderSound.BUBBLES to Envelope(
        797,
        97, 78, 59, 43, 33, 92, 77, 58, 43, 96, 93, 68, 51, 39, 97, 100,
        78, 62, 48, 38, 31, 24, 20, 16, 12, 10, 8, 6, 4, 3, 2, 1,
    ),
    ReminderSound.CHIME to Envelope(
        1600,
        75, 66, 60, 91, 80, 73, 100, 91, 84, 76, 68, 61, 57, 52, 48, 44,
        40, 36, 33, 31, 29, 26, 24, 22, 20, 18, 17, 14, 12, 9, 7, 4,
    ),
    ReminderSound.DROPLET to Envelope(
        922,
        100, 86, 73, 68, 77, 75, 63, 52, 45, 39, 34, 29, 25, 22, 19, 16,
        14, 12, 11, 9, 8, 7, 6, 5, 5, 4, 3, 2, 2, 1, 1, 0,
    ),
    ReminderSound.GLASS_BELL to Envelope(
        1800,
        100, 97, 88, 80, 74, 68, 63, 58, 54, 50, 46, 43, 40, 37, 35, 32,
        30, 28, 26, 24, 23, 21, 20, 18, 17, 16, 15, 14, 11, 9, 7, 5,
    ),
    ReminderSound.MARIMBA to Envelope(
        897,
        100, 84, 69, 59, 51, 99, 95, 82, 72, 64, 57, 51, 46, 41, 36, 32,
        29, 25, 23, 20, 18, 16, 15, 13, 11, 10, 9, 8, 6, 5, 4, 2,
    ),
    ReminderSound.PING to Envelope(
        1200,
        100, 92, 86, 79, 74, 69, 65, 61, 57, 53, 49, 47, 43, 41, 38, 36,
        33, 31, 29, 27, 26, 24, 23, 21, 20, 19, 16, 14, 12, 9, 7, 5,
    ),
    ReminderSound.STREAM to Envelope(
        1600,
        28, 56, 56, 84, 100, 96, 86, 82, 97, 89, 100, 88, 100, 86, 87, 86,
        98, 94, 97, 86, 86, 86, 81, 87, 66, 72, 58, 65, 47, 45, 31, 25,
    ),
    ReminderSound.TWO_DROPS to Envelope(
        1100,
        98, 80, 67, 58, 49, 41, 35, 29, 100, 85, 72, 63, 54, 47, 40, 34,
        29, 25, 21, 18, 16, 13, 11, 10, 8, 7, 6, 5, 4, 3, 2, 1,
    ),
)

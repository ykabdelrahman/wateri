package com.wateri.core.designsystem.visual

import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.wateri.core.designsystem.R
import com.wateri.core.designsystem.theme.WateriTheme

/** Bundled Lottie animations (authored for Wateri; generator in `tools/designsystem/gen_lottie.py`). */
object WateriLottie {
    /** Paper-confetti burst, 2 s, transparent background. */
    val confetti: Int = R.raw.lottie_confetti

    /** Radiating shine behind a badge or the goal figure, 2 s loop. */
    val shine: Int = R.raw.lottie_shine
}

/**
 * Plays a raw-resource Lottie file. [iterations] = [LottieConstants.IterateForever] loops. Playback
 * pauses while the animation is scrolled off screen. Under reduced motion the animation is not played and [onFinished] fires immediately.
 */
@Composable
fun LottieAsset(
    @RawRes res: Int,
    modifier: Modifier = Modifier,
    iterations: Int = 1,
    playing: Boolean = true,
    speed: Float = 1f,
    onFinished: () -> Unit = {},
) {
    val reduced = WateriTheme.motion.reduced
    val onScreen = rememberOnScreen()
    val composition = rememberLottieComposition(LottieCompositionSpec.RawRes(res)).value
    val state = animateLottieCompositionAsState(
        composition = composition,
        isPlaying = playing && !reduced && onScreen.value,
        iterations = iterations,
        speed = speed,
    )
    val finished = rememberUpdatedState(onFinished)
    LaunchedEffect(state.isAtEnd, reduced) {
        if (reduced || (state.isAtEnd && iterations != LottieConstants.IterateForever)) finished.value()
    }
    if (!reduced) {
        LottieAnimation(composition = composition, progress = {
            state.progress
        }, modifier = modifier.trackOnScreen(onScreen))
    }
}

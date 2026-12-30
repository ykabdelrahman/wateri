package com.wateri.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Motion tokens. UI transitions stay ≤ 250 ms with a strong ease-out; springs are reserved for the
 * water (fill rises with weight, settles without wobble) and for playful moments (mascot, badges).
 * When [reduced] is true (system "Remove animations"), components skip movement and keep fades.
 */
@Immutable
data class WateriMotion(
    val short: Int = 150,
    val medium: Int = 250,
    val long: Int = 400,
    /** Entering / responding: starts fast, lands softly. */
    val easeOut: Easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f),
    /** On-screen movement and morphs. */
    val easeInOut: Easing = CubicBezierEasing(0.77f, 0f, 0.175f, 1f),
    /** Sheets and drawers (iOS-like). */
    val easeDrawer: Easing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f),
    /** Water level: heavy, slightly under-damped so a big pour overshoots a hair and settles. */
    val fillSpring: SpringSpec<Float> = spring(dampingRatio = 0.82f, stiffness = 55f),
    /** Playful bounce for the mascot, badges and the add button. */
    val bounceSpring: SpringSpec<Float> = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow),
    /** Press feedback scale-down/up. */
    val pressSpring: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = Spring.StiffnessHigh),
    val reduced: Boolean = false,
) {
    fun <T> fast(): FiniteAnimationSpec<T> = tween(short, easing = easeOut)

    fun <T> standard(): FiniteAnimationSpec<T> = tween(medium, easing = easeOut)

    fun <T> emphasized(): FiniteAnimationSpec<T> = tween(long, easing = easeInOut)
}

val LocalWateriMotion = staticCompositionLocalOf { WateriMotion() }

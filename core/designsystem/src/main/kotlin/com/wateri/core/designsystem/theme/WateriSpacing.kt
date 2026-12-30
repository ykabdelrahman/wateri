package com.wateri.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 4 dp grid. `screen` is the horizontal page gutter; `minTouch` the 48 dp accessibility floor. */
@Immutable
data class WateriSpacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 48.dp,
    val screen: Dp = 20.dp,
    val minTouch: Dp = 48.dp,
)

val LocalWateriSpacing = staticCompositionLocalOf { WateriSpacing() }

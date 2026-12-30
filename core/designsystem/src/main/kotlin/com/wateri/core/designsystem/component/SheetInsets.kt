package com.wateri.core.designsystem.component

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

/**
 * System-bar space for [WateriBottomSheet], read ONCE in the calling (activity) window and handed to the sheet as
 * fixed values.
 *
 * Why not M3's default `contentWindowInsets`: M3 1.4 consumes the top inset by the sheet's current offset
 * (`consumeWindowInsets(WindowInsets(top = sheetState.offset))`), so a sheet that reaches the status bar pads its
 * top by "status bar minus offset". Its height then depends on its own position, and its Expanded anchor
 * (window height minus sheet height) moves whenever it moves: the sheet jitters while it is held at the top.
 *
 * Here the sheet never reaches the status bar ([top] is kept clear above it, outside the sheet), its top padding
 * is always zero, and only the bottom bar is applied inside, as a fixed [bottom] inset. M3 pads the keyboard on
 * its own container, which consumes this bottom inset while the keyboard is up.
 */
@Immutable
internal class SheetInsets(val top: Dp, val bottom: WindowInsets)

@Composable
internal fun rememberSheetInsets(): SheetInsets {
    val density = LocalDensity.current
    val bars = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    val top = bars.only(WindowInsetsSides.Top).getTop(density)
    val bottom = bars.only(WindowInsetsSides.Bottom).getBottom(density)
    return remember(top, bottom, density) {
        SheetInsets(top = with(density) { top.toDp() }, bottom = WindowInsets(bottom = bottom))
    }
}

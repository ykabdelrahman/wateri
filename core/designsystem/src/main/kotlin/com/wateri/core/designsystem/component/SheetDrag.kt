package com.wateri.core.designsystem.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Drag-to-dismiss for [WateriBottomSheet], used instead of the M3 sheet gestures.
 *
 * The sheet only ever moves DOWN from its resting place: [offset] is clamped at 0, so pushing the sheet up past
 * its top (or a finger held there that wobbles by a few px) never moves it. Upward travel beyond the top is kept
 * as slack in `raw`, so a finger that went up must come back to where the clamp began before the sheet follows
 * it down again. This replaces the M3 anchored drag, which on the Infinix X6531 kept bouncing the sheet every
 * ~0.9 s after it was pushed to the top (research/screens/phone/s27-sheets/REPORT.md).
 *
 * [dismissDistance] (px) and [dismissVelocity] (px/s) decide whether a release closes the sheet. Once a release
 * starts [onDismiss], the sheet ignores every further drag, scroll and fling until it returns: a second touch while
 * the sheet slides away must not cancel the hide halfway and leave the sheet stuck partly off-screen.
 */
internal class SheetDrag(
    private val scope: CoroutineScope,
    private val dismissDistance: Float,
    private val dismissVelocity: Float,
    private val onDismiss: suspend () -> Unit,
) {
    private var raw = 0f
    private var springBack: Job? = null

    /** True from the release that closes the sheet until [onDismiss] returns. */
    var dismissing = false
        private set

    /** How far the sheet is pulled down from its resting place, in px (never negative). */
    var offset by mutableFloatStateOf(0f)
        private set

    /** Applies a finger delta (positive = down) and returns the part that moved the sheet. */
    fun drag(delta: Float): Float {
        if (dismissing) return 0f
        if (springBack?.isActive == true) {
            springBack?.cancel()
            raw = offset // a new gesture caught the sheet while it sprang back
        }
        val before = offset
        raw += delta
        offset = raw.coerceAtLeast(0f)
        return offset - before
    }

    /** Ends a gesture: closes the sheet when it was pulled far or fast enough, otherwise springs it back. */
    fun release(velocity: Float) {
        if (dismissing) return
        raw = 0f
        val pulled = offset
        if (pulled <= 0f) return
        if (pulled > dismissDistance || velocity > dismissVelocity) {
            dismissing = true
            scope.launch {
                try {
                    onDismiss()
                } finally {
                    dismissing = false
                }
            }
        } else {
            springBack = scope.launch {
                animate(pulled, 0f, animationSpec = spring(stiffness = Spring.StiffnessMedium)) { value, _ ->
                    offset = value
                }
            }
        }
    }

    /**
     * Routes the sheet content's scroll into the drag: a downward pull that the content cannot scroll moves the
     * sheet, an upward pull first lifts a pulled sheet back before the content scrolls, and a release ends the
     * gesture. Upward pulls at the end of the content are dropped, so nothing stretches or moves. While the sheet is
     * [dismissing], nothing is consumed and nothing is cancelled.
     */
    val connection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (dismissing || source != NestedScrollSource.UserInput || available.y >= 0f || offset <= 0f) {
                return Offset.Zero
            }
            return Offset(0f, drag(available.y.coerceAtLeast(-offset)))
        }

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            if (dismissing || source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
            drag(available.y)
            return Offset(0f, available.y)
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            if (dismissing || offset <= 0f) return Velocity.Zero
            release(available.y)
            return available
        }
    }
}

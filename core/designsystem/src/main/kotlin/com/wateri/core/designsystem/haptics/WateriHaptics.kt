package com.wateri.core.designsystem.haptics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/** A [HapticFeedback] that does nothing while [enabled] returns false, and otherwise forwards to [delegate]. */
class GatedHapticFeedback(private val delegate: HapticFeedback, private val enabled: () -> Boolean) :
    HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
        if (enabled()) delegate.performHapticFeedback(hapticFeedbackType)
    }
}

/** Never vibrates: the default of [LocalWateriHaptics] (previews, tests, anything outside the app root). */
object NoHaptics : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

/**
 * The app's haptic feedback, already gated by the user's "Haptics" setting: call
 * `LocalWateriHaptics.current.performHapticFeedback(...)` and never check the setting yourself. It is our own
 * local, not [LocalHapticFeedback], because every dialog and bottom-sheet window re-provides the platform one.
 */
val LocalWateriHaptics = staticCompositionLocalOf<HapticFeedback> { NoHaptics }

/**
 * Provides [LocalWateriHaptics] for [content], on while [enabled]. [LocalHapticFeedback] is overridden with the
 * same gate, so Compose's built-in haptics in the main window (text selection and the like) follow the setting
 * too; those inside dialog or sheet windows still use the platform default.
 */
@Composable
fun ProvideWateriHaptics(enabled: Boolean, content: @Composable () -> Unit) {
    val platform = LocalHapticFeedback.current
    val on by rememberUpdatedState(enabled)
    val gated = remember(platform) { GatedHapticFeedback(platform) { on } }
    CompositionLocalProvider(
        LocalWateriHaptics provides gated,
        LocalHapticFeedback provides gated,
        content = content,
    )
}

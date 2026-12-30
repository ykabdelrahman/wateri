package com.wateri.core.designsystem.haptics

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.window.Dialog
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WateriHapticsTest {
    @get:Rule
    val compose = createComposeRule()

    private class Recording : HapticFeedback {
        val performed = mutableListOf<HapticFeedbackType>()

        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            performed += hapticFeedbackType
        }
    }

    private val platform = Recording()

    @Test
    fun `the gate follows the setting, also for the overridden platform local`() {
        var enabled by mutableStateOf(true)
        lateinit var app: HapticFeedback
        lateinit var builtIn: HapticFeedback
        compose.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides platform) {
                ProvideWateriHaptics(enabled) {
                    app = LocalWateriHaptics.current
                    builtIn = LocalHapticFeedback.current
                }
            }
        }

        app.performHapticFeedback(HapticFeedbackType.Confirm)
        assertThat(platform.performed).containsExactly(HapticFeedbackType.Confirm)

        enabled = false
        compose.waitForIdle()
        app.performHapticFeedback(HapticFeedbackType.Confirm)
        builtIn.performHapticFeedback(HapticFeedbackType.LongPress)
        assertThat(platform.performed).containsExactly(HapticFeedbackType.Confirm)
    }

    @Test
    fun `a dialog window keeps the gated app haptics`() {
        lateinit var inDialog: HapticFeedback
        compose.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides platform) {
                ProvideWateriHaptics(enabled = false) {
                    Dialog(onDismissRequest = {}) { inDialog = LocalWateriHaptics.current }
                }
            }
        }
        compose.waitForIdle()

        inDialog.performHapticFeedback(HapticFeedbackType.Confirm)
        assertThat(platform.performed).isEmpty()
    }

    @Test
    fun `without a provider nothing vibrates`() {
        NoHaptics.performHapticFeedback(HapticFeedbackType.Confirm)
        lateinit var outside: HapticFeedback
        compose.setContent { outside = LocalWateriHaptics.current }
        assertThat(outside).isSameInstanceAs(NoHaptics)
    }
}

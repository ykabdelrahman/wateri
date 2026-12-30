package com.wateri.core.designsystem.component

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** A swipe either way closes the bar without running its action. */
@RunWith(AndroidJUnit4::class)
class WateriSnackbarTest {
    @get:Rule
    val compose = createComposeRule()

    private val results = mutableListOf<SnackbarResult>()

    private fun show(vararg messages: String) = compose.setContent {
        val state = remember { SnackbarHostState() }
        LaunchedEffect(Unit) {
            messages.forEach { results += state.showSnackbar(it, "Undo", duration = SnackbarDuration.Indefinite) }
        }
        WateriTheme { WateriSnackbarHost(state) }
    }

    /** A thumb crossing the bar, starting on [message]; the text alone is too narrow for a real swipe. */
    private fun swipe(message: String, distance: Dp) {
        compose.onNodeWithText(message).performTouchInput {
            swipe(center, center + Offset(distance.toPx(), 0f), durationMillis = 300)
        }
        compose.waitForIdle()
    }

    @Test
    fun `swiping right dismisses`() {
        show("Logged")
        swipe("Logged", 200.dp)
        assertThat(results).containsExactly(SnackbarResult.Dismissed)
        compose.onNodeWithText("Logged").assertDoesNotExist()
    }

    @Test
    fun `swiping left dismisses and the next message still shows`() {
        show("First", "Second")
        swipe("First", (-200).dp)
        assertThat(results).containsExactly(SnackbarResult.Dismissed)
        compose.onNodeWithText("Second").assertIsDisplayed()
    }

    @Test
    fun `the action still works`() {
        show("Logged")
        compose.onNodeWithText("Undo").performClick()
        compose.waitForIdle()
        assertThat(results).containsExactly(SnackbarResult.ActionPerformed)
    }
}

package com.wateri.core.designsystem.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class WateriTimePickerTest {
    @get:Rule
    val compose = createComposeRule()

    private val time = LocalTime.of(17, 23)
    private var result: LocalTime? = null
    private var dismissed = false

    private fun show() = compose.setContent {
        WateriTheme {
            WateriTimePicker(time, onPick = { result = it }, onDismiss = { dismissed = true })
        }
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land")
    fun `landscape opens directly on the fields with the confirmation beside them`() {
        show()
        val done = compose.onNodeWithContentDescription("Done").assertIsDisplayed()
        val button = done.getBoundsInRoot()
        val hours = compose.onAllNodes(hasSetTextAction())[0].assertIsDisplayed().getBoundsInRoot()
        assertThat(button.right.value).isAtMost(hours.left.value)
        assertThat(button.bottom.value).isGreaterThan(hours.top.value)
        done.performClick()
        assertThat(result).isEqualTo(time)
        assertThat(dismissed).isTrue()
    }

    @Test
    @Config(qualifiers = "w390dp-h800dp-port")
    fun `switching between clock and keyboard then closing does not submit a time`() {
        show()
        compose.onNodeWithText("Keyboard").performClick()
        compose.onAllNodes(hasSetTextAction())[0].assertIsDisplayed()
        compose.onNodeWithText("Clock").performClick()
        compose.onNodeWithContentDescription("Close").performClick()
        assertThat(result).isNull()
        assertThat(dismissed).isTrue()
    }
}

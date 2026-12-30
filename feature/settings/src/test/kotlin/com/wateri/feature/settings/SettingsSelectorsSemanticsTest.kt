package com.wateri.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.reminder.Reminder
import com.wateri.feature.settings.appearance.LayoutPicker
import com.wateri.feature.settings.component.CheckRow
import com.wateri.feature.settings.reminders.ReminderActions
import com.wateri.feature.settings.reminders.RemindersUiState
import com.wateri.feature.settings.reminders.StaticSchedule
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** W2: settings selectors without a ripple keep their role, state and click action. */
@RunWith(AndroidJUnit4::class)
class SettingsSelectorsSemanticsTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(content: @Composable () -> Unit) = compose.setContent { WateriTheme { content() } }

    private fun hasRole(role: Role) = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

    @Test
    fun `check rows are radio buttons or checkboxes with state`() {
        show {
            var metric by remember { mutableStateOf(true) }
            var multi by remember { mutableStateOf(false) }
            Column {
                CheckRow("Metric", checked = metric, onClick = { metric = true })
                CheckRow("Imperial", checked = !metric, onClick = { metric = false })
                CheckRow("Tea", checked = multi, onClick = { multi = !multi }, multiple = true)
            }
        }
        val metric = compose.onNode(hasText("Metric") and isSelectable())
        metric.assert(hasRole(Role.RadioButton)).assertIsSelected().assertHasClickAction()
        compose.onNode(hasText("Imperial") and isSelectable()).assertIsNotSelected().performClick()
        metric.assertIsNotSelected()
        val tea = compose.onNode(hasText("Tea") and isToggleable())
        tea.assert(hasRole(Role.Checkbox)).assertIsOff().performClick()
        tea.assertIsOn()
    }

    @Test
    fun `layout tiles are radio buttons`() {
        var picked: HomeLayout? = null
        show { LayoutPicker(HomeLayout.CHARACTER, colorFill = false, onSelect = { picked = it }) }
        compose.onNode(hasText("Ring") and isSelectable()).assert(hasRole(Role.RadioButton)).assertIsNotSelected()
            .assertHasClickAction().performClick()
        assertThat(picked).isEqualTo(HomeLayout.RING)
    }

    @Test
    fun `custom reminder row is one switch with a separate delete button`() {
        val reminder = Reminder(id = 7, timeOfDay = LocalTime.of(9, 0), isEnabled = false, isDefault = false)
        var toggled: Boolean? = null
        var deleted: Reminder? = null
        show {
            StaticSchedule(
                RemindersUiState(loading = false, customReminders = listOf(reminder)),
                ReminderActions(onReminderEnabled = { _, on -> toggled = on }, onDeleteReminder = { deleted = it }),
            )
        }
        val delete = hasContentDescription("Delete the", substring = true)
        compose.onNode(delete).assert(hasRole(Role.Button)).performClick()
        assertThat(deleted).isEqualTo(reminder)
        assertThat(toggled).isNull()
        val row = compose.onNode(isToggleable() and hasRole(Role.Switch) and !delete)
        row.assertIsOff().assertHasClickAction().performClick()
        assertThat(toggled).isTrue()
        compose.onNodeWithContentDescription("Delete the", substring = true).assertHasClickAction()
    }
}

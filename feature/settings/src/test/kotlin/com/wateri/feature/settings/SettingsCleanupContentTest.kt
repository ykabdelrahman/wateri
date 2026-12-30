package com.wateri.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.reminder.ReminderMessage
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.feature.settings.appearance.HomeScreenActions
import com.wateri.feature.settings.appearance.HomeScreenContent
import com.wateri.feature.settings.appearance.PreferencesUiState
import com.wateri.feature.settings.component.AmountSheet
import com.wateri.feature.settings.navigation.NotificationPermissionRoute
import com.wateri.feature.settings.reminders.ReminderActions
import com.wateri.feature.settings.reminders.ReminderAdvancedContent
import com.wateri.feature.settings.reminders.ReminderMessagesContent
import com.wateri.feature.settings.reminders.RemindersContent
import com.wateri.feature.settings.reminders.RemindersUiState
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** W4a settings clean-up: rows that only show when they do something, and the goal sheet's range check. */
@RunWith(AndroidJUnit4::class)
class SettingsCleanupContentTest {
    @get:Rule
    val compose = createComposeRule()

    private fun showOptions(settings: ReminderSettings) = compose.setContent {
        WateriTheme {
            ReminderAdvancedContent(RemindersUiState(loading = false, settings = settings), ReminderActions(), {})
        }
    }

    @Test
    fun `reminder options is the screen title and skip-for shows only while skipping is on`() {
        showOptions(ReminderSettings(snoozeAfterLogMinutes = null))
        compose.onNodeWithText("Reminder options").assertIsDisplayed()
        compose.onNodeWithText("Skip for").assertDoesNotExist()
        compose.onNodeWithText("When this is on, a reminder that comes soon after you log a drink is skipped.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `skip-for and its explanation show while skipping is on`() {
        showOptions(ReminderSettings(snoozeAfterLogMinutes = 45))
        compose.onNodeWithText("Skip for").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("A reminder is skipped if you logged a drink in the last 45 minutes.")
            .performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `summary time shows only while the summary is on`() {
        showOptions(ReminderSettings(summaryEnabled = true, summaryTime = LocalTime.of(21, 30)))
        compose.onNodeWithText("Summary time").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `summary time is hidden while the summary is off`() {
        showOptions(ReminderSettings(summaryEnabled = false))
        compose.onNodeWithText("Summary time").assertDoesNotExist()
    }

    @Test
    fun `reminders screen no longer repeats the sounds and permission rows`() {
        compose.setContent {
            WateriTheme {
                RemindersContent(RemindersUiState(loading = false), ReminderActions(), onNavigate = {}, onBack = {})
            }
        }
        compose.onNodeWithText("Reminder options").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Notification sounds").assertDoesNotExist()
        compose.onNodeWithText("Permission").assertDoesNotExist()
    }

    @Test
    fun `blocked reminders link to Android permission controls`() {
        var openedPermission = false
        compose.setContent {
            WateriTheme {
                RemindersContent(
                    RemindersUiState(loading = false),
                    ReminderActions(),
                    onNavigate = { openedPermission = it == NotificationPermissionRoute },
                    onBack = {},
                    notificationsAllowed = false,
                )
            }
        }
        compose.onNodeWithText("Allow notifications").performScrollTo().performClick()
        compose.runOnIdle { assertThat(openedPermission).isTrue() }
    }

    @Test
    fun `a custom message is deleted only after confirming`() {
        val deleted = mutableListOf<Long>()
        val mine = ReminderMessage(id = 9, text = "Sip now", isActive = true, isCustom = true)
        compose.setContent {
            WateriTheme {
                ReminderMessagesContent(
                    RemindersUiState(loading = false, settings = ReminderSettings(messages = listOf(mine))),
                    ReminderActions(onDeleteMessage = { deleted += it }),
                    onBack = {},
                )
            }
        }
        compose.onNodeWithContentDescription("Delete message").performScrollTo().performClick()
        compose.onNodeWithText("Delete this message?").assertIsDisplayed()
        compose.runOnIdle { assertThat(deleted).isEmpty() }

        compose.onNodeWithText("Delete").performClick()
        compose.runOnIdle { assertThat(deleted).containsExactly(9L) }
    }

    private fun showHomeScreen(layout: HomeLayout) = compose.setContent {
        WateriTheme {
            HomeScreenContent(
                PreferencesUiState(
                    loading = false,
                    settings = AppSettings(homeLayout = layout),
                    profile = ProfileDefaults.PROFILE,
                ),
                HomeScreenActions(),
                onBack = {},
            )
        }
    }

    @Test
    fun `water fill tilt is enabled for the character layout`() {
        showHomeScreen(HomeLayout.CHARACTER)
        compose.onNode(hasText("Tilt with phone") and isToggleable()).performScrollTo().assertIsEnabled()
    }

    @Test
    fun `water fill tilt is disabled for ring and the water level indicator is gone`() {
        showHomeScreen(HomeLayout.RING)
        compose.onNode(hasText("Tilt with phone") and isToggleable()).performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("Water level indicator").assertDoesNotExist()
    }

    private fun showGoalSheet(digits: String) = compose.setContent {
        WateriTheme {
            AmountSheet(
                title = "Water intake goal",
                unitLabel = "ml",
                initialDigits = digits,
                onConfirm = {},
                onDismiss = {},
                note = "Between 500 ml and 10,000 ml.",
                isValid = { it in 500..10_000 },
            )
        }
    }

    @Test
    fun `goal below the range cannot be confirmed`() {
        showGoalSheet("300")
        compose.onNodeWithContentDescription("Done").assertIsNotEnabled()
        compose.onNodeWithText("Between 500 ml and 10,000 ml.").assertIsDisplayed()
    }

    @Test
    fun `goal inside the range can be confirmed`() {
        showGoalSheet("2500")
        compose.onNodeWithContentDescription("Done").assertIsEnabled()
    }
}

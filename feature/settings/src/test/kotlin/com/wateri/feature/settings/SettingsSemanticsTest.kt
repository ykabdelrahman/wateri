package com.wateri.feature.settings

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsToggleable
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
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
import com.wateri.core.model.reminder.ReminderSettings
import com.wateri.feature.settings.home.SettingsEntry
import com.wateri.feature.settings.home.SettingsEnvironment
import com.wateri.feature.settings.home.SettingsHomeActions
import com.wateri.feature.settings.home.SettingsHomeContent
import com.wateri.feature.settings.home.SettingsHomeUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Settings home under TalkBack: a heading, section headings, rows that act, switches that toggle. */
@RunWith(AndroidJUnit4::class)
class SettingsSemanticsTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(actions: SettingsHomeActions = SettingsHomeActions()) = compose.setContent {
        WateriTheme {
            SettingsHomeContent(
                state = SettingsHomeUiState(loading = false, profile = ProfileDefaults.PROFILE, cupCount = 4),
                env = SettingsEnvironment(notificationsAllowed = true, versionName = "1.0.0 (1)"),
                actions = actions,
            )
        }
    }

    @Test
    fun `title and sections are headings`() {
        show()
        compose.onNode(hasText("Settings") and isHeading()).assertExists()
        compose.onNode(hasText("Notifications") and isHeading()).assertExists()
    }

    @Test
    fun `reminders that cannot be delivered say why`() {
        compose.setContent {
            WateriTheme {
                SettingsHomeContent(
                    state = SettingsHomeUiState(loading = false, reminders = ReminderSettings(isEnabled = true)),
                    env = SettingsEnvironment(notificationsAllowed = false, versionName = "1.0.0 (1)"),
                    actions = SettingsHomeActions(),
                )
            }
        }
        compose.onNodeWithText("Needs notification permission").assertExists()
    }

    @Test
    fun `navigation rows are buttons`() {
        show()
        compose.onNodeWithText("Reminders").performScrollTo().assertHasClickAction()
        compose.onNodeWithText("My cups").performScrollTo().assertHasClickAction()
    }

    @Test
    fun `haptics row is one switch`() {
        var toggled: SettingsEntry? = null
        show(SettingsHomeActions(onToggle = { entry, _ -> toggled = entry }))
        val row = compose.onNode(hasText("Haptics") and isToggleable())
        row.performScrollTo().assertIsToggleable()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .performClick()
        assertThat(toggled).isEqualTo(SettingsEntry.HAPTICS)
    }

    @Test
    fun `search field has a label`() {
        show()
        compose.onNodeWithContentDescription("Search settings").assertExists()
    }
}

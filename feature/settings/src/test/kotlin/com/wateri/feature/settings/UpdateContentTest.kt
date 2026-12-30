package com.wateri.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.settings.update.UpdateActions
import com.wateri.feature.settings.update.UpdateFailure
import com.wateri.feature.settings.update.UpdateManifest
import com.wateri.feature.settings.update.UpdateNotes
import com.wateri.feature.settings.update.UpdatePhase
import com.wateri.feature.settings.update.UpdateRelease
import com.wateri.feature.settings.update.UpdateScreenContent
import com.wateri.feature.settings.update.UpdateUiState
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The update screen shows the right action and release notes for each phase. */
@RunWith(AndroidJUnit4::class)
class UpdateContentTest {
    @get:Rule
    val compose = createComposeRule()

    private val release = UpdateRelease(
        manifest = UpdateManifest("1.1.0", 5, "abc", 2048, UpdateNotes(en = listOf("Smoother reminders"))),
        notes = listOf("Smoother reminders"),
    )

    private fun content(phase: UpdatePhase) {
        compose.setContent {
            WateriTheme {
                UpdateScreenContent(UpdateUiState(phase), installedVersion = "1.0.0 (1)", UpdateActions(), onBack = {})
            }
        }
    }

    @Test
    fun `idle offers a check and shows the installed version`() {
        content(UpdatePhase.Idle)
        compose.onNodeWithText("Automatically check for updates").assertIsDisplayed()
        compose.onNodeWithText("Check for updates").assertIsDisplayed()
        compose.onNodeWithText("Installed version: 1.0.0 (1)").assertIsDisplayed()
    }

    @Test
    fun `an available release shows its notes and a download button`() {
        content(UpdatePhase.Available(release))
        compose.onNodeWithText("Version 1.1.0").assertIsDisplayed()
        compose.onNodeWithText("Smoother reminders").assertIsDisplayed()
        compose.onNodeWithText("Download").assertIsDisplayed()
    }

    @Test
    fun `a verified download offers install`() {
        val apk = File.createTempFile("wateri", ".apk").apply { deleteOnExit() }
        content(UpdatePhase.ReadyToInstall(release, apk))
        compose.onNodeWithText("Downloaded and verified").assertIsDisplayed()
        compose.onNodeWithText("Install").assertIsDisplayed()
    }

    @Test
    fun `a network failure explains itself and offers a retry`() {
        content(UpdatePhase.Failed(UpdateFailure.Network))
        compose.onNodeWithText("Try again").assertIsDisplayed()
        compose.onNodeWithText(
            "Couldn’t reach the update server. Check your connection and try again.",
        ).assertIsDisplayed()
    }
}

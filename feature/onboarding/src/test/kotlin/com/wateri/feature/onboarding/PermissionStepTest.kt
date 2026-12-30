package com.wateri.feature.onboarding

import android.Manifest
import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.onboarding.step.PermissionStep
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Found on the phone (W6): a grant made while the step is showing must not be reported as "No problem". */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class PermissionStepTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `allow after an outside grant says reminders are on`() {
        var asked by mutableStateOf(false)
        compose.setContent {
            WateriTheme { PermissionStep(asked, completing = false, onAsked = { asked = true }, onFinish = {}) }
        }
        shadowOf(ApplicationProvider.getApplicationContext<Application>())
            .grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        compose.onNodeWithText("Allow notifications").performClick()

        compose.onNodeWithText("Reminders are on. You can change when they arrive in Settings.").assertIsDisplayed()
    }
}

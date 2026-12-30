package com.wateri.core.designsystem.achievement

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.achievement.AchievementId
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Notifications use [AchievementCopy.title]; it must name every badge exactly as the in-app copy does. */
@RunWith(AndroidJUnit4::class)
class AchievementCopyTest {
    @get:Rule
    val compose = createComposeRule()

    private val resources = ApplicationProvider.getApplicationContext<android.app.Application>().resources

    @Test
    fun `resource titles match the composable titles for every achievement`() {
        val composed = mutableMapOf<AchievementId, String>()
        compose.setContent {
            AchievementId.entries.forEach { id -> composed[id] = AchievementCopy.text(id) { "" }.title }
        }
        compose.waitForIdle()

        AchievementId.entries.forEach { id ->
            assertThat(AchievementCopy.title(resources, id)).isEqualTo(composed.getValue(id))
        }
        assertThat(AchievementCopy.title(resources, AchievementId.FIRST_DRINK)).isEqualTo("First Drink Logged")
    }
}

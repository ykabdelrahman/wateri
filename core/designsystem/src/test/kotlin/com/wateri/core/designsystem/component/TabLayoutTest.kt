package com.wateri.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class TabLayoutTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(direction: LayoutDirection) = compose.setContent {
        WateriTheme {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                TabLayout(
                    controls = { Text("Controls", Modifier.fillMaxWidth().height(64.dp)) },
                ) { Text("Content", Modifier.fillMaxSize()) }
            }
        }
    }

    private fun bounds(label: String) = compose.onNodeWithText(label).assertIsDisplayed().getBoundsInRoot()

    @Test
    @Config(qualifiers = "w360dp-h720dp-port")
    fun `phone shows controls above the page`() {
        show(LayoutDirection.Ltr)
        assertThat(bounds("Controls").bottom.value).isAtMost(bounds("Content").top.value)
    }

    @Test
    @Config(qualifiers = "w760dp-h360dp-land")
    fun `wide displays show controls to the left of the content in English`() {
        show(LayoutDirection.Ltr)
        assertThat(bounds("Controls").right.value).isAtMost(bounds("Content").left.value)
    }

    @Test
    @Config(qualifiers = "w760dp-h360dp-land")
    fun `wide displays show controls to the right of the content in Arabic`() {
        show(LayoutDirection.Rtl)
        assertThat(bounds("Controls").left.value).isAtLeast(bounds("Content").right.value)
    }
}

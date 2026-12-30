package com.wateri.feature.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.feature.history.alllogs.AllLogsContent
import com.wateri.feature.history.alllogs.AllLogsUiState
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Until the logs are read the pages show their own chrome: no spinner, and no claim that nothing was logged. */
@RunWith(AndroidJUnit4::class)
class HistoryLoadingTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(content: @Composable () -> Unit) = compose.setContent { WateriTheme(content = content) }

    private fun assertNoSpinner() =
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).assertDoesNotExist()

    private fun assertHistoryChromeOnly() {
        compose.onNodeWithText("History").assertIsDisplayed()
        compose.onNodeWithText("Today").assertIsDisplayed()
        assertNoSpinner()
        compose.onNodeWithText("Log a drink").assertDoesNotExist()
        compose.onNodeWithText("All logged drinks").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = TALL)
    fun `history shows its title and period while loading`() {
        show { HistoryContent(HistoryUiState(), HistoryActions()) }
        assertHistoryChromeOnly()
    }

    @Test
    @Config(qualifiers = "w840dp-h390dp-land")
    fun `wide history shows its title and period while loading`() {
        show { HistoryContent(HistoryUiState(), HistoryActions()) }
        assertHistoryChromeOnly()
    }

    @Test
    @Config(qualifiers = TALL)
    fun `an empty day offers all logged drinks once it is known to be empty`() {
        val day = LocalDate.of(2026, 10, 21)
        show { HistoryContent(HistoryUiState(isLoading = false, from = day, to = day, today = day), HistoryActions()) }
        compose.onNodeWithText("All logged drinks").assertExists()
    }

    @Test
    fun `all logged drinks does not claim to be empty while loading`() {
        show { AllLogsContent(AllLogsUiState(), onBack = {}, onEditLog = {}) }
        compose.onNodeWithText("All logged drinks").assertIsDisplayed()
        assertNoSpinner()
        compose.onNodeWithText("No drinks logged", substring = true).assertDoesNotExist()
    }

    @Test
    fun `all logged drinks says so when nothing was ever logged`() {
        show { AllLogsContent(AllLogsUiState(isLoading = false), onBack = {}, onEditLog = {}) }
        compose.onNodeWithText("No drinks logged", substring = true).assertIsDisplayed()
    }

    private companion object {
        /** Tall enough that the lazy list composes what sits under the chart. */
        const val TALL = "w400dp-h1600dp"
    }
}

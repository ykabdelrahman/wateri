package com.wateri.core.designsystem.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.CircleAction
import com.wateri.core.designsystem.component.SectionHeader
import com.wateri.core.designsystem.component.SegmentedTabs
import com.wateri.core.designsystem.component.ToggleRow
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.theme.WateriThemes
import com.wateri.core.designsystem.visual.ConfettiOverlay
import com.wateri.core.model.appearance.DarkMode
import com.wateri.core.model.appearance.ThemeId

/**
 * Debug catalogue of every token, component and visual, with its own theme / dark-mode switcher.
 * The app exposes it from a debug-only route; nothing here is used by real screens.
 */
@Composable
fun DesignGallery(
    modifier: Modifier = Modifier,
    initialThemeId: ThemeId = ThemeId.DEFAULT,
    onBack: (() -> Unit)? = null,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val systemDark = WateriTheme.colors.isDark
    var themeIndex by remember {
        mutableIntStateOf(WateriThemes.all.indexOfFirst { it.id == initialThemeId }.coerceAtLeast(0))
    }
    var dark by rememberSaveable { mutableStateOf(systemDark) }
    var confetti by remember { mutableStateOf<Int?>(null) }
    WateriTheme(WateriThemes.all[themeIndex].id, if (dark) DarkMode.DARK else DarkMode.LIGHT) {
        Box(modifier.fillMaxSize().background(WateriTheme.colors.background)) {
            Column(
                Modifier.widthIn(max = 660.dp).fillMaxSize().align(Alignment.TopCenter)
                    .statusBarsPadding().navigationBarsPadding().imePadding()
                    .padding(horizontal = 20.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onBack != null) CircleAction(WateriIcons.Ui.back, "Back", onBack)
                    Text(
                        "Design gallery",
                        style = WateriTheme.typography.title,
                        color = WateriTheme.colors.text,
                        modifier = Modifier.semantics { heading() },
                    )
                }
                SegmentedTabs(listOf("Art", "Controls", "Style"), tab, { tab = it })
                key(tab) {
                    Column(
                        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SegmentedTabs(
                            WateriThemes.all.map {
                                stringResource(it.nameRes)
                            },
                            themeIndex,
                            { themeIndex = it },
                        )
                        WateriCard { ToggleRow("Dark mode", checked = dark, onCheckedChange = { dark = it }) }
                        when (tab) {
                            0 -> VisualSections(onCelebrate = { confetti = (confetti ?: 0) + 1 })
                            1 -> ComponentSections()
                            else -> TokenSections()
                        }
                    }
                }
            }
            ConfettiOverlay(trigger = confetti, onFinished = { confetti = null })
        }
    }
}

/** A titled block of the gallery. */
@Composable
internal fun GallerySection(title: String, content: @Composable ColumnScope.() -> Unit) {
    SectionHeader(title)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
}

@Preview(widthDp = 380, heightDp = 2400)
@Composable
private fun DesignGalleryPreview() = DesignGallery()

package com.wateri.feature.settings.profile

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.SegmentedTabs
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.CharacterSilhouettes
import com.wateri.core.designsystem.visual.CompanionNames
import com.wateri.core.designsystem.visual.CompanionTile
import com.wateri.core.designsystem.visual.FillLayer
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.designsystem.visual.WaterFillCharacter
import com.wateri.core.model.appearance.CharacterCategory
import com.wateri.core.model.appearance.CharacterId
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.Decorative
import com.wateri.feature.settings.component.SettingsTopBar

internal object CharacterCatalog {
    val byCategory = CharacterCategory.entries.associateWith(CharacterSilhouettes::inCategory)

    @StringRes
    fun name(id: CharacterId): Int? = CompanionNames.find(id)?.name

    @StringRes
    fun title(category: CharacterCategory): Int = when (category) {
        CharacterCategory.STANDARD -> R.string.settings_characters_standard
        CharacterCategory.BEACH -> R.string.settings_characters_beach
        CharacterCategory.RELAXED -> R.string.settings_characters_relaxed
        CharacterCategory.BUSINESS -> R.string.settings_characters_business
        CharacterCategory.ANIMALS -> R.string.settings_characters_animals
        CharacterCategory.OTHER -> R.string.settings_characters_other
    }
}

@Composable
internal fun CharacterSelectionContent(selected: CharacterId, onSelect: (CharacterId) -> Unit, onBack: () -> Unit) {
    var level by rememberSaveable { mutableIntStateOf(0) }
    val gutter = WateriTheme.spacing.screen
    Box(Modifier.fillMaxSize().background(WateriTheme.colors.background), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 860.dp).fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            SettingsTopBar(stringResource(R.string.settings_characters), onBack)
            BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = gutter)) {
                val fontScale = LocalDensity.current.fontScale
                val split = maxWidth >= 590.dp && maxWidth > maxHeight
                val sceneHeight = (maxHeight * if (split) 0.52f else 0.27f).coerceIn(118.dp, 198.dp)
                val preview: @Composable () -> Unit = {
                    CharacterPreview(selected, level, { level = it }, sceneHeight)
                }
                when {
                    split -> Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column(Modifier.weight(0.44f).verticalScroll(rememberScrollState())) { preview() }
                        CharacterGrid(selected, level, onSelect, Modifier.weight(0.56f))
                    }

                    maxHeight < 395.dp || (fontScale > 1.45f && maxHeight < 510.dp) -> {
                        CharacterGrid(selected, level, onSelect, Modifier.fillMaxSize(), preview)
                    }

                    else -> Column(Modifier.fillMaxSize()) {
                        preview()
                        CharacterGrid(selected, level, onSelect, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterPreview(selected: CharacterId, levelIndex: Int, onLevel: (Int) -> Unit, height: Dp) {
    val colors = WateriTheme.colors
    val info = CompanionNames[selected]
    val water = listOf(FillLayer(colors.water, 1f))
    Crossfade(
        selected,
        Modifier.fillMaxWidth().height(height).clip(WateriTheme.shapes.large),
        WateriTheme.motion.standard(),
        label = "companion",
    ) { id ->
        Lagoon(Modifier.fillMaxSize(), character = id) {
            Decorative(Modifier.align(Alignment.Center).width(height * 0.97f)) {
                WaterFillCharacter(levelIndex / 2f, water, Modifier.fillMaxWidth(), id)
            }
        }
    }
    Text(
        stringResource(R.string.settings_friend_name, stringResource(info.name), stringResource(info.kind)),
        style = WateriTheme.typography.titleSmall,
        color = colors.text,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp).semantics { heading() },
    )
    val label = stringResource(R.string.settings_preview)
    SegmentedTabs(
        options = listOf(
            stringResource(R.string.settings_preview_empty),
            stringResource(R.string.settings_preview_half),
            stringResource(R.string.settings_preview_full),
        ),
        selectedIndex = levelIndex,
        onSelect = onLevel,
        modifier = Modifier.padding(bottom = 8.dp).semantics { contentDescription = label },
    )
}

/** Keep the large live preview in view. Only the visible portraits need to be drawn while browsing. */
@Composable
private fun CharacterGrid(
    selected: CharacterId,
    level: Int,
    onSelect: (CharacterId) -> Unit,
    modifier: Modifier,
    preview: (@Composable () -> Unit)? = null,
) {
    val cell = if (LocalDensity.current.fontScale >= 1.5f) 132.dp else 95.dp
    LazyVerticalGrid(
        columns = GridCells.Adaptive(cell),
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        if (preview != null) {
            item(key = "preview", span = { GridItemSpan(maxLineSpan) }) { preview() }
        }
        CharacterCatalog.byCategory.forEach { (category, ids) ->
            item(key = category, span = { GridItemSpan(maxLineSpan) }, contentType = "section") {
                Text(
                    stringResource(CharacterCatalog.title(category)),
                    style = WateriTheme.typography.titleSmall,
                    color = WateriTheme.colors.text,
                    modifier = Modifier.padding(top = 12.dp, bottom = 10.dp).semantics { heading() },
                )
            }
            items(ids, key = { it.value }, contentType = { "portrait" }) { id ->
                CompanionTile(id, id == selected, { onSelect(id) }, Modifier.padding(bottom = 10.dp), level / 2f)
            }
        }
    }
}

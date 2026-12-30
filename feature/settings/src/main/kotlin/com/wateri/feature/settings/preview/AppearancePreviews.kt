package com.wateri.feature.settings.preview

import androidx.compose.runtime.Composable
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.appearance.CharacterId
import com.wateri.feature.settings.appearance.HomeScreenActions
import com.wateri.feature.settings.appearance.HomeScreenContent
import com.wateri.feature.settings.appearance.PreferencesUiState
import com.wateri.feature.settings.appearance.ThemeContent
import com.wateri.feature.settings.drinks.DrinkGroups
import com.wateri.feature.settings.drinks.DrinkTypesContent
import com.wateri.feature.settings.drinks.DrinkTypesUiState
import com.wateri.feature.settings.general.UnitsContent
import com.wateri.feature.settings.profile.CharacterSelectionContent
import com.wateri.feature.settings.profile.ProfileActions
import com.wateri.feature.settings.profile.ProfileContent
import com.wateri.feature.settings.profile.ProfileUiState

private val previewPreferences = PreferencesUiState(loading = false, settings = AppSettings(), profile = previewProfile)

@ThemePreviews
@Composable
private fun ThemePreview() = WateriTheme {
    ThemeContent(previewPreferences, onTheme = {}, onDarkMode = {}, onBack = {})
}

@ThemePreviews
@Composable
private fun HomeScreenPreview() = WateriTheme {
    HomeScreenContent(previewPreferences, HomeScreenActions(), onBack = {})
}

@ThemePreviews
@Composable
private fun UnitsPreview() = WateriTheme {
    UnitsContent(previewPreferences, onVolume = {}, onWeight = {}, onBack = {})
}

@ThemePreviews
@Composable
private fun ProfilePreview() = WateriTheme {
    ProfileContent(ProfileUiState(loading = false, profile = previewProfile), ProfileActions(), onOpenCharacters = {
    }, onBack = {})
}

@ThemePreviews
@Composable
private fun CharactersPreview() = WateriTheme {
    CharacterSelectionContent(CharacterId("male0"), onSelect = {}, onBack = {})
}

@ThemePreviews
@Composable
private fun DrinkTypesPreview() = WateriTheme {
    val all = DrinkCatalog.all
    DrinkTypesContent(
        DrinkTypesUiState(
            loading = false,
            active = all.filter {
                it.isActive
            }.take(5),
            catalogue = DrinkGroups.group(all).take(2),
        ),
        onActive = { _, _ -> },
        onReorder = {},
        onOpenCustom = {},
        onBack = {},
    )
}

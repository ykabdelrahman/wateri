package com.wateri.feature.log

import androidx.compose.runtime.Composable
import com.wateri.core.designsystem.component.ThemePreviews
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.domain.drink.DrinkCatalog
import java.time.LocalDate
import java.time.LocalTime

private val previewState = LogUiState(
    loading = false,
    drinks = DrinkCatalog.defaultActive,
    selected = DrinkCatalog.byId(DrinkCatalog.WATER_ID),
    digits = "250",
    date = LocalDate.of(2026, 10, 20),
    time = LocalTime.of(18, 45),
    today = LocalDate.of(2026, 10, 20),
)

@ThemePreviews
@Composable
private fun OtherDrinksPreview() = WateriTheme { LogContent(previewState, LogActions()) }

@ThemePreviews
@Composable
private fun OtherDrinksSearchPreview() = WateriTheme {
    LogContent(
        previewState.copy(
            searchOpen = true,
            query = "tea",
            drinks = DrinkCatalog.defaultActive.filter {
                "Tea" in
                    it.name
            },
        ),
        LogActions(),
    )
}

@ThemePreviews
@Composable
private fun EditDrinkPreview() = WateriTheme {
    LogContent(previewState.copy(mode = LogMode.EDIT, digits = "500"), LogActions())
}

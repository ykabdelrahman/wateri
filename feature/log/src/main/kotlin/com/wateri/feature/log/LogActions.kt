package com.wateri.feature.log

import com.wateri.core.designsystem.component.NumberPadKey
import com.wateri.core.model.drink.DrinkType
import java.time.LocalDate
import java.time.LocalTime

/** Event callbacks of [LogContent]; defaults are no-ops for previews. */
data class LogActions(
    val onClose: () -> Unit = {},
    val onToggleSearch: () -> Unit = {},
    val onQueryChange: (String) -> Unit = {},
    val onSelect: (DrinkType) -> Unit = {},
    val onPreset: (Int) -> Unit = {},
    val onKey: (NumberPadKey) -> Unit = {},
    val onDateChange: (LocalDate) -> Unit = {},
    val onTimeChange: (LocalTime) -> Unit = {},
    val onSubmit: () -> Unit = {},
    val onDelete: () -> Unit = {},
)

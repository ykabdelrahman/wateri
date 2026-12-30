package com.wateri.core.model.drink

/** Where a drink entry was created; used for history display and CSV export. */
enum class DrinkLogSource {
    APP,
    NOTIFICATION,
    WIDGET,
    SHORTCUT,
    IMPORT,
}

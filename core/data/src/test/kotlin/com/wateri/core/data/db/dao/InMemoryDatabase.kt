package com.wateri.core.data.db.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.wateri.core.data.db.WateriDatabase
import com.wateri.core.data.db.entity.CupEntity
import com.wateri.core.data.db.entity.DrinkLogEntity

/** A fresh, unseeded in-memory [WateriDatabase] on Robolectric's SQLite; close it in `@After`. */
fun inMemoryDatabase(): WateriDatabase =
    Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), WateriDatabase::class.java)
        .allowMainThreadQueries()
        .build()

fun logEntity(loggedAt: Long, hydrated: Double = 250.0, archived: Boolean = false, id: Long = 0) = DrinkLogEntity(
    id = id,
    loggedAt = loggedAt,
    volumeMl = hydrated,
    hydratedMl = hydrated,
    drinkTypeId = 1,
    cupName = "Glass",
    cupIcon = "glass",
    cupColorHex = "#2196F3",
    hydrationFactor = 1.0,
    source = "APP",
    notes = null,
    isArchived = archived,
    goalAtLogMl = 2_000.0,
)

fun cupEntity(name: String, orderIndex: Int, archived: Boolean = false, id: Long = 0) = CupEntity(
    id = id,
    orderIndex = orderIndex,
    name = name,
    volumeMl = 250.0,
    icon = "glass",
    colorHex = "#2196F3",
    drinkTypeId = 1,
    hydrationFactor = 1.0,
    isArchived = archived,
)

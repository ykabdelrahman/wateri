package com.wateri.core.data.db.seed

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/** Inserts [SeedStatements] inside the database-creation transaction, so a fresh install is never half-seeded. */
class DatabaseSeeder : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        SeedStatements.all().forEach { db.execSQL(it.sql, it.args) }
    }
}

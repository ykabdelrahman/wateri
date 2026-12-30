package com.wateri.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.wateri.core.common.time.AppClock
import com.wateri.core.data.datastore.WateriPreferences
import com.wateri.core.data.db.DatabaseMigrations
import com.wateri.core.data.db.WateriDatabase
import com.wateri.core.data.db.dao.AchievementDao
import com.wateri.core.data.db.dao.CupDao
import com.wateri.core.data.db.dao.DrinkLogDao
import com.wateri.core.data.db.dao.DrinkTypeDao
import com.wateri.core.data.db.dao.ReminderDao
import com.wateri.core.data.db.seed.DatabaseSeeder
import com.wateri.core.data.time.AppClockAdapter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): WateriDatabase =
        Room.databaseBuilder(context, WateriDatabase::class.java, WateriDatabase.NAME)
            .addCallback(DatabaseSeeder())
            .addMigrations(*DatabaseMigrations.ALL)
            .build()

    @Provides
    fun drinkLogDao(db: WateriDatabase): DrinkLogDao = db.drinkLogDao()

    @Provides
    fun cupDao(db: WateriDatabase): CupDao = db.cupDao()

    @Provides
    fun drinkTypeDao(db: WateriDatabase): DrinkTypeDao = db.drinkTypeDao()

    @Provides
    fun reminderDao(db: WateriDatabase): ReminderDao = db.reminderDao()

    @Provides
    fun achievementDao(db: WateriDatabase): AchievementDao = db.achievementDao()

    @Provides
    @Singleton
    fun preferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile(WateriPreferences.FILE_NAME) }

    /** The `java.time.Clock` injected into domain use cases. */
    @Provides
    @Singleton
    fun clock(appClock: AppClock): Clock = AppClockAdapter(appClock)
}

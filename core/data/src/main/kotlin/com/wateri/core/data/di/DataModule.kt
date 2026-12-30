package com.wateri.core.data.di

import com.wateri.core.data.backup.JsonBackupCodec
import com.wateri.core.data.repository.DataStoreProfileRepository
import com.wateri.core.data.repository.DataStoreSettingsRepository
import com.wateri.core.data.repository.RoomAchievementRepository
import com.wateri.core.data.repository.RoomCupRepository
import com.wateri.core.data.repository.RoomDrinkLogRepository
import com.wateri.core.data.repository.RoomDrinkTypeRepository
import com.wateri.core.data.repository.RoomReminderRepository
import com.wateri.core.data.repository.RoomTransactionRunner
import com.wateri.core.domain.backup.BackupCodec
import com.wateri.core.domain.reminder.QuickLogHandler
import com.wateri.core.domain.repository.AchievementRepository
import com.wateri.core.domain.repository.CupRepository
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.DrinkTypeRepository
import com.wateri.core.domain.repository.ProfileRepository
import com.wateri.core.domain.repository.ReminderRepository
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.domain.repository.TransactionRunner
import com.wateri.core.domain.usecase.QuickLogCupUseCase
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
    @Binds
    @Singleton
    fun drinkLogRepository(impl: RoomDrinkLogRepository): DrinkLogRepository

    @Binds
    @Singleton
    fun cupRepository(impl: RoomCupRepository): CupRepository

    @Binds
    @Singleton
    fun drinkTypeRepository(impl: RoomDrinkTypeRepository): DrinkTypeRepository

    @Binds
    @Singleton
    fun reminderRepository(impl: RoomReminderRepository): ReminderRepository

    @Binds
    @Singleton
    fun achievementRepository(impl: RoomAchievementRepository): AchievementRepository

    @Binds
    @Singleton
    fun profileRepository(impl: DataStoreProfileRepository): ProfileRepository

    @Binds
    @Singleton
    fun settingsRepository(impl: DataStoreSettingsRepository): SettingsRepository

    @Binds
    fun transactionRunner(impl: RoomTransactionRunner): TransactionRunner

    @Binds
    fun backupCodec(impl: JsonBackupCodec): BackupCodec

    /** Notification / widget / shortcut quick-log (contract from S2's `reminder` package). */
    @Binds
    fun quickLogHandler(impl: QuickLogCupUseCase): QuickLogHandler
}

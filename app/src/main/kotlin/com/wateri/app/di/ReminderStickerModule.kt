package com.wateri.app.di

import com.wateri.core.designsystem.visual.CompanionPainter
import com.wateri.core.designsystem.visual.sticker
import com.wateri.core.notifications.notification.ReminderSticker
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object ReminderStickerModule {
    @Provides
    fun reminderSticker(): ReminderSticker = ReminderSticker { id, side -> CompanionPainter(id).sticker(side) }
}

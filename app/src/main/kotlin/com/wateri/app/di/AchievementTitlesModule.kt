package com.wateri.app.di

import android.content.Context
import com.wateri.core.common.locale.AppLocales
import com.wateri.core.designsystem.achievement.AchievementCopy
import com.wateri.core.notifications.notification.AchievementTitles
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

/** Achievement notifications name badges with the design system's copy, in the app language at posting time. */
@Module
@InstallIn(SingletonComponent::class)
object AchievementTitlesModule {
    @Provides
    fun achievementTitles(@ApplicationContext context: Context): AchievementTitles =
        AchievementTitles { id -> AchievementCopy.title(AppLocales.localized(context).resources, id) }
}

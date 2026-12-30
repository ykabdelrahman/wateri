package com.wateri.feature.home.banner

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface BannerModule {
    @Binds
    fun reminderHealthSource(impl: MonitorReminderHealthSource): ReminderHealthSource

    @Binds
    fun bannerDismissals(impl: PrefsBannerDismissals): BannerDismissals
}

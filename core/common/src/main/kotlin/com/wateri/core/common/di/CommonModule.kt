package com.wateri.core.common.di

import com.wateri.core.common.coroutines.DefaultDispatcherProvider
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.common.locale.AppLocaleWeekendDays
import com.wateri.core.common.locale.WeekendDays
import com.wateri.core.common.text.AndroidDisplayNames
import com.wateri.core.common.text.DisplayNames
import com.wateri.core.common.time.AppClock
import com.wateri.core.common.time.SystemAppClock
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface CommonModule {
    @Binds
    @Singleton
    fun bindAppClock(impl: SystemAppClock): AppClock

    @Binds
    @Singleton
    fun bindDispatcherProvider(impl: DefaultDispatcherProvider): DispatcherProvider

    @Binds
    fun bindDisplayNames(impl: AndroidDisplayNames): DisplayNames

    @Binds
    fun bindWeekendDays(impl: AppLocaleWeekendDays): WeekendDays
}

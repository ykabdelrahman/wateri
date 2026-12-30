package com.wateri.core.notifications.di

import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.domain.achievement.AchievementNotifier
import com.wateri.core.domain.reminder.ReminderMessageFormatter
import com.wateri.core.domain.reminder.ReminderScheduler
import com.wateri.core.notifications.alarm.AlarmGateway
import com.wateri.core.notifications.alarm.AlarmReminderScheduler
import com.wateri.core.notifications.alarm.AndroidAlarmGateway
import com.wateri.core.notifications.alarm.PrefsScheduledIdStore
import com.wateri.core.notifications.alarm.ScheduledIdStore
import com.wateri.core.notifications.health.AndroidReminderHealthProbe
import com.wateri.core.notifications.health.ReminderHealthProbe
import com.wateri.core.notifications.notification.AndroidAchievementNotifier
import com.wateri.core.notifications.notification.AndroidNotificationPoster
import com.wateri.core.notifications.notification.AndroidReminderStrings
import com.wateri.core.notifications.notification.NotificationPoster
import com.wateri.core.notifications.notification.ReminderStrings
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface NotificationsModule {
    @Binds
    fun reminderScheduler(impl: AlarmReminderScheduler): ReminderScheduler

    @Binds
    fun alarmGateway(impl: AndroidAlarmGateway): AlarmGateway

    @Binds
    fun scheduledIdStore(impl: PrefsScheduledIdStore): ScheduledIdStore

    @Binds
    fun notificationPoster(impl: AndroidNotificationPoster): NotificationPoster

    @Binds
    fun achievementNotifier(impl: AndroidAchievementNotifier): AchievementNotifier

    @Binds
    fun reminderStrings(impl: AndroidReminderStrings): ReminderStrings

    @Binds
    fun reminderHealthProbe(impl: AndroidReminderHealthProbe): ReminderHealthProbe

    companion object {
        /** Locale-aware volumes in reminder texts; random message choice. */
        @Provides
        fun messageFormatter(): ReminderMessageFormatter =
            ReminderMessageFormatter(formatVolume = { volume, unit -> VolumeFormatter.format(volume, unit) })
    }
}

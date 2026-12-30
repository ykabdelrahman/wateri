package com.wateri.core.notifications.notification

import android.content.Context
import android.content.res.Resources
import com.wateri.core.common.locale.AppLocales
import com.wateri.core.common.text.DrinkNames
import com.wateri.core.notifications.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Reads reminder text in the app language: receivers have no activity, so AppLocales supplies the resources. */
internal class AndroidReminderStrings @Inject constructor(@ApplicationContext private val context: Context) :
    ReminderStrings {
    private val resources: Resources get() = AppLocales.localized(context).resources

    override val reminderTitle: String get() = resources.getString(R.string.notifications_reminder_title)

    override val defaultName: String get() = DefaultReminderTexts.defaultName(resources)

    override fun template(template: String): String = DefaultReminderTexts.template(resources, template)

    override fun cupName(name: String): String = DrinkNames.localized(resources, name)

    override fun quickLogLabel(volume: String, cupName: String): String =
        resources.getString(R.string.notifications_quick_log_label, volume, cupName)
}

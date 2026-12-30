package com.wateri.core.common.locale

import android.annotation.SuppressLint
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import androidx.core.os.LocaleListCompat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * The app language (per-app locale): the system "App languages" setting on Android 13+, AppCompat on 8–12.
 * Nothing wraps contexts by hand: activities get the language from AppCompat, and code that runs without an
 * activity (receivers, widgets, shortcuts) asks [localized] for a configuration context.
 *
 * Numbers always use Latin digits: a language whose default digits are not Latin (Arabic) is stored with the
 * `-u-nu-latn` extension, so resources, `String.format` and `NumberFormat` all agree (docs/LOCALIZATION.md).
 * On 8–12 the choice is also kept in our own preferences, because AppCompat only loads its copy once an activity
 * starts, and a reminder can fire long before that.
 *
 * Lint's AppBundleLocaleChanges does not see `:app`, which turns off bundle language splits.
 */
@SuppressLint("AppBundleLocaleChanges")
object AppLocales {
    private const val PREFS = "app_locale"
    private const val KEY_TAGS = "tags"
    private const val NUMBERS = "nu"
    private const val LATIN = "latn"

    /** Primary language of the chosen locale ("ar"), or null when the app follows the system. */
    fun selectedLanguage(context: Context): String? = current(context)[0]?.language

    /** Switches the app to [languageTag] ("en", "ar"), or back to the system language when null. */
    fun select(context: Context, languageTag: String?) {
        val locales = languageTag?.let { LocaleListCompat.create(latinDigits(Locale.forLanguageTag(it))) }
            ?: LocaleListCompat.getEmptyLocaleList()
        apply(context, locales)
    }

    /**
     * Process start: on 8–12 hand the stored choice back to AppCompat and make it the default locale (so formatters
     * in receivers follow it); on every version move a system-picked Arabic onto Latin digits.
     */
    fun restore(context: Context) {
        val locales = current(context)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU && !locales.isEmpty) {
            AppCompatDelegate.setApplicationLocales(locales)
            LocaleList.setDefault(LocaleList.forLanguageTags(locales.toLanguageTags()))
        }
        val primary = locales[0] ?: return
        val latin = latinDigits(primary)
        if (latin != primary) apply(context, LocaleListCompat.create(latin))
    }

    /** The app locale for formatting; the default locale when the app follows the system. */
    fun locale(context: Context): Locale = current(context)[0] ?: Locale.getDefault()

    /** [context] whose resources use the app language; [context] itself when the app follows the system. */
    fun localized(context: Context): Context {
        val locales = current(context)
        if (locales.isEmpty) return context
        val config = Configuration(context.resources.configuration)
        config.setLocales(LocaleList.forLanguageTags(locales.toLanguageTags()))
        return context.createConfigurationContext(config)
    }

    /**
     * The chosen locales, readable from any context. AppCompat's own getter needs a live activity on Android 13+
     * and is empty before the first activity on 8–12, so this reads the platform or our copy directly.
     */
    fun current(context: Context): LocaleListCompat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        LocaleListCompat.wrap(context.getSystemService(LocaleManager::class.java).applicationLocales)
    } else {
        LocaleListCompat.forLanguageTags(prefs(context).getString(KEY_TAGS, null).orEmpty())
    }

    /** [locale] with `-u-nu-latn` when its own digits are not Latin (Arabic); other locales unchanged. */
    fun latinDigits(locale: Locale): Locale =
        if (locale.getUnicodeLocaleType(NUMBERS) != null || DecimalFormatSymbols.getInstance(locale).zeroDigit == '0') {
            locale
        } else {
            Locale.Builder().setLocale(locale).setUnicodeLocaleKeyword(NUMBERS, LATIN).build()
        }

    private fun apply(context: Context, locales: LocaleListCompat) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Straight to the platform: AppCompat's setter is a no-op on 13+ until an activity exists.
            context.getSystemService(LocaleManager::class.java).applicationLocales =
                LocaleList.forLanguageTags(locales.toLanguageTags())
        } else {
            prefs(context).edit { putString(KEY_TAGS, locales.toLanguageTags()) }
            AppCompatDelegate.setApplicationLocales(locales)
        }
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

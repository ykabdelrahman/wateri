package com.wateri.core.common.format

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import com.wateri.core.common.R
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Unit symbols in the language of [Locale] ("ml", "مل"), read from `common_unit_*` resources so a new language
 * only needs a strings file. [install] runs once at process start; without it (JVM tests) the enum's English
 * symbol is used.
 *
 * Lint: [app] is the application context, which lives as long as the process; and `:app` turns off bundle
 * language splits, so every language's resources are on the device.
 */
@SuppressLint("StaticFieldLeak", "AppBundleLocaleChanges")
object UnitSymbols {
    @Volatile
    private var app: Context? = null
    private val resources = ConcurrentHashMap<Locale, Resources>()

    fun install(context: Context) {
        app = context.applicationContext
        resources.clear()
    }

    fun of(unit: VolumeUnit, locale: Locale = Locale.getDefault()): String = text(resOf(unit), locale) ?: unit.symbol

    fun of(unit: WeightUnit, locale: Locale = Locale.getDefault()): String = text(resOf(unit), locale) ?: unit.symbol

    private fun text(@StringRes id: Int, locale: Locale): String? {
        val context = app ?: return null
        return resources.getOrPut(locale) {
            val config = Configuration(context.resources.configuration).apply { setLocale(locale) }
            context.createConfigurationContext(config).resources
        }.getString(id)
    }

    @StringRes
    fun resOf(unit: VolumeUnit): Int = when (unit) {
        VolumeUnit.ML -> R.string.common_unit_ml
        VolumeUnit.L -> R.string.common_unit_l
        VolumeUnit.US_OZ -> R.string.common_unit_us_oz
        VolumeUnit.UK_OZ -> R.string.common_unit_uk_oz
    }

    @StringRes
    fun resOf(unit: WeightUnit): Int = when (unit) {
        WeightUnit.KG -> R.string.common_unit_kg
        WeightUnit.LB -> R.string.common_unit_lb
    }
}

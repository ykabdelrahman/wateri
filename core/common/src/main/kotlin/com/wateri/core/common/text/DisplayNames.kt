package com.wateri.core.common.text

import android.content.Context
import android.content.res.Resources
import com.wateri.core.common.locale.AppLocales
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Stored names as the user reads them, for code without a UI context (view models, receivers). */
fun interface DisplayNames {
    /** A built-in drink's English [name] in the app language; any other name unchanged. */
    fun drink(name: String): String
}

internal class AndroidDisplayNames @Inject constructor(@ApplicationContext private val context: Context) :
    DisplayNames {
    @Volatile
    private var cached: Pair<String, Resources>? = null

    override fun drink(name: String): String = DrinkNames.localized(resources(), name)

    private fun resources(): Resources {
        val tags = AppLocales.current(context).toLanguageTags()
        cached?.let { (key, res) -> if (key == tags) return res }
        return AppLocales.localized(context).resources.also { cached = tags to it }
    }
}

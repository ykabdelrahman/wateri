package com.wateri.feature.settings.about

/**
 * The app's legal and help pages, hosted on Wateri's own site. They used to be bundled screens; they now open in the
 * browser (the app sends nothing with the link, exactly like the scientific sources) so they can be corrected
 * without shipping an app update. Arabic opens the `/ar/…` page; every other language opens the default page.
 *
 * Keep the paths in step with the `wateri-site` repository, which publishes these pages.
 */
object AboutLinks {
    private const val BASE = "https://wateri.vercel.app"

    /** Privacy policy, Terms of use and Support, localized for [language] ("ar" → the Arabic page). */
    fun privacy(language: String): String = page("privacy", language)

    fun terms(language: String): String = page("terms", language)

    fun support(language: String): String = page("support", language)

    private fun page(path: String, language: String): String =
        if (language == "ar") "$BASE/ar/$path" else "$BASE/$path"
}

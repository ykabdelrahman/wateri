package com.wateri.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Tabular, lining figures so counting numbers (ml, %, kg) don't jitter while they animate. */
private const val TABULAR = "tnum, lnum"

/**
 * One family per script, tight 1.2 ratio scale. `display*` and `number*` are for hydration figures and always use
 * tabular figures; everything else is UI text.
 */
@Immutable
data class WateriTypography(
    /** The goal / intake hero figure ("2,700 ml"). */
    val numberHero: TextStyle,
    /** Large picker readouts (weight "75 kg", "250 ml"). */
    val numberLarge: TextStyle,
    /** Inline stats ("920 ml · 34%"). */
    val numberMedium: TextStyle,
    /** Screen titles ("Settings", "History"). */
    val headline: TextStyle,
    /** Onboarding questions, sheet titles. */
    val title: TextStyle,
    /** Row titles, section headers, card titles. */
    val titleSmall: TextStyle,
    val body: TextStyle,
    val bodySmall: TextStyle,
    /** Buttons and tabs. */
    val label: TextStyle,
    val labelSmall: TextStyle,
    /** Axis ticks, badges, metadata. */
    val caption: TextStyle,
    /** Primary button label, with at least 4.5:1 contrast on each theme’s button face. */
    val pillLabel: TextStyle,
    private val script: Script = Script.Latin,
) {
    /** Latin uses Figtree; Arabic uses IBM Plex Sans Arabic with the same sizes and weights. */
    enum class Script(internal val family: FontFamily, internal val arabic: Boolean) {
        Latin(Figtree, arabic = false),
        Arabic(ArabicFontFamily, arabic = true),
    }

    companion object {
        val Default = build(Script.Latin)
        val Arabic = build(Script.Arabic)

        /** [language] is an ISO 639 code, e.g. `Locale.getLanguage()`. */
        fun forLanguage(language: String): WateriTypography = if (language == "ar") Arabic else Default

        private fun build(script: Script) = with(Styles(script)) {
            WateriTypography(
                numberHero = style(52, 56, 800, -0.02).copy(fontFeatureSettings = TABULAR),
                numberLarge = style(42, 48, 800, -0.025).copy(fontFeatureSettings = TABULAR),
                numberMedium = style(17, 22, 700, 0.0).copy(fontFeatureSettings = TABULAR),
                headline = style(32, 38, 800, -0.028),
                title = style(23, 29, 800, -0.018),
                titleSmall = style(17, 23, 700, -0.009),
                body = style(16, 23, 500, -0.005),
                bodySmall = style(14, 20, 500, 0.0),
                label = style(16, 21, 700, -0.004),
                labelSmall = style(14, 18, 700, 0.0),
                caption = style(12, 16, 600, 0.004).copy(fontFeatureSettings = TABULAR),
                pillLabel = style(19, 24, 800, 0.1 / 19),
                script = script,
            )
        }
    }

    /**
     * Every Material 3 slot mapped to the script's bundled family with sp-only metrics, so stock components (text fields,
     * date/time pickers, dialogs) never mix our styles with Material's defaults.
     */
    fun toMaterial(): Typography = with(Styles(script)) {
        Typography(
            displayLarge = numberHero,
            displayMedium = numberLarge,
            displaySmall = style(34, 40, 700, -0.01),
            headlineLarge = style(32, 38, 700, -0.01),
            headlineMedium = headline,
            headlineSmall = style(24, 30, 650, -0.005),
            titleLarge = title,
            titleMedium = titleSmall,
            titleSmall = style(14, 20, 600, 0.0),
            bodyLarge = body,
            bodyMedium = bodySmall,
            bodySmall = style(12, 16, 400, 0.0),
            labelLarge = label,
            labelMedium = labelSmall,
            labelSmall = style(11, 16, 500, 0.01),
        )
    }
}

/**
 * [tracking] is given in em for readability but stored in sp (`size × tracking`): Material's text-field label
 * animation lerps between styles and crashes when em meets sp. Arabic is cursive, so tracking would break the
 * joins: it is zero there, and display/headline slots (`size ≥ 24`) get ~10% more line height for Plex Arabic's
 * taller ascenders and descenders.
 */
private class Styles(private val script: WateriTypography.Script) {
    fun style(size: Int, line: Int, weight: Int, tracking: Double) = TextStyle(
        fontFamily = script.family,
        fontSize = size.sp,
        lineHeight = (if (script.arabic && size >= TALL_FROM) (line * TALL_FACTOR).roundToInt() else line).sp,
        fontWeight = FontWeight(weight),
        letterSpacing = if (script.arabic) 0.sp else (size * tracking).sp,
    )

    private companion object {
        const val TALL_FROM = 24
        const val TALL_FACTOR = 1.1
    }
}

val LocalWateriTypography = staticCompositionLocalOf { WateriTypography.Default }

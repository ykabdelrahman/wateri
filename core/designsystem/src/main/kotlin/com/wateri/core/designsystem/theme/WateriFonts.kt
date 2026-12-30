package com.wateri.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.wateri.core.designsystem.R

private fun figtree(weight: Int) = Font(
    resId = R.font.figtree_variable,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

/** Figtree (OFL, bundled variable font): a friendly geometric sans close to Avenir Next. */
val Figtree = FontFamily(figtree(400), figtree(500), figtree(600), figtree(650), figtree(700), figtree(800))

/**
 * IBM Plex Sans Arabic 1.005 (OFL, static TTFs) for the Arabic UI: Figtree has no Arabic glyphs. Medium is not
 * bundled (size); 500 resolves to Regular and 650 to Bold by the usual weight matching.
 */
val ArabicFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

/**
 * The typography for the current app language. The activity recreates on a language change, so reading the
 * configuration's first locale is enough.
 */
@Composable
@ReadOnlyComposable
fun wateriTypographyForLocale(): WateriTypography =
    WateriTypography.forLanguage(LocalConfiguration.current.locales[0].language)

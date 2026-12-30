package com.wateri.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.wateri.core.designsystem.R

/** Named hues grouped in rows of five. The stored value is always the colour itself, never its position. */
object DrinkPalette {
    internal val labels = linkedMapOf(
        Color(0xFF3498DB) to R.string.ds_colour_lake_blue,
        Color(0xFF22C3D6) to R.string.ds_colour_aqua,
        Color(0xFF16A085) to R.string.ds_colour_teal,
        Color(0xFF1F3A93) to R.string.ds_colour_navy_blue,
        Color(0xFF5B2EE0) to R.string.ds_colour_violet,
        Color(0xFFA8D5A2) to R.string.ds_colour_mint_green,
        Color(0xFFA4D65E) to R.string.ds_colour_lime_green,
        Color(0xFF2ECC71) to R.string.ds_colour_emerald,
        Color(0xFF4CAF50) to R.string.ds_colour_leaf_green,
        Color(0xFFA69F6B) to R.string.ds_colour_olive,
        Color(0xFFF4E53A) to R.string.ds_colour_lemon,
        Color(0xFFE2B007) to R.string.ds_colour_gold,
        Color(0xFFF5A623) to R.string.ds_colour_amber,
        Color(0xFFF57C1F) to R.string.ds_colour_orange,
        Color(0xFFFFB38A) to R.string.ds_colour_peach,
        Color(0xFFFF6F61) to R.string.ds_colour_coral,
        Color(0xFFC0161B) to R.string.ds_colour_cherry_red,
        Color(0xFFE91E8C) to R.string.ds_colour_pink,
        Color(0xFF7B1FA2) to R.string.ds_colour_purple,
        Color(0xFFB39DDB) to R.string.ds_colour_lilac,
        Color(0xFFC8BC98) to R.string.ds_colour_sand,
        Color(0xFFA0705A) to R.string.ds_colour_mocha,
        Color(0xFFA0522D) to R.string.ds_colour_sienna,
        Color(0xFFA55418) to R.string.ds_colour_cinnamon,
        Color(0xFF5D4037) to R.string.ds_colour_cocoa,
        Color(0xFFC3C7CC) to R.string.ds_colour_silver,
        Color(0xFFB0BEC5) to R.string.ds_colour_blue_grey,
        Color(0xFF8E9196) to R.string.ds_colour_slate_grey,
        Color(0xFF4A3426) to R.string.ds_colour_coffee_brown,
        Color(0xFF2B1D14) to R.string.ds_colour_espresso,
    )

    val colors: List<Color> = labels.keys.toList()

    /** `#rrggbb` → [Color]; malformed input yields [fallback]. */
    fun parseHex(hex: String, fallback: Color = colors.first()): Color {
        val digits = hex.removePrefix("#")
        if (digits.length != 6 && digits.length != 8) return fallback
        val value = digits.toLongOrNull(16) ?: return fallback
        return if (digits.length == 6) Color(0xFF000000 or value) else Color(value)
    }

    /** [Color] → lowercase `#rrggbb` (alpha dropped). */
    fun toHex(color: Color): String = "#%06x".format(color.toArgb() and 0xFFFFFF)
}

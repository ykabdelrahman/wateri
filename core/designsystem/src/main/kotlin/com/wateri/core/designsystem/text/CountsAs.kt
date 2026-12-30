package com.wateri.core.designsystem.text

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.R
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import java.util.Locale
import kotlin.math.abs

/**
 * "250 ml · counts as 225 ml" when a drink's hydration factor made it count for something other than its volume,
 * else just "250 ml". Used wherever a single drink is shown next to totals (Home, History, the "Logged" message).
 */
object CountsAs {
    /** Half a millilitre of slack, so float noise never prints "250 ml · counts as 250 ml". */
    fun differs(volume: Milliliters, hydrated: Milliliters): Boolean = abs(volume.value - hydrated.value) >= 0.5

    fun format(
        resources: Resources,
        volume: Milliliters,
        hydrated: Milliliters,
        unit: VolumeUnit,
        locale: Locale,
    ): String {
        val drunk = VolumeFormatter.format(volume, unit, locale)
        if (!differs(volume, hydrated)) return drunk
        return resources.getString(R.string.ds_counts_as, drunk, VolumeFormatter.format(hydrated, unit, locale))
    }
}

@Composable
@ReadOnlyComposable
fun countsAs(volume: Milliliters, hydrated: Milliliters, unit: VolumeUnit): String {
    val locale = LocalConfiguration.current.locales[0]
    val drunk = VolumeFormatter.format(volume, unit, locale)
    if (!CountsAs.differs(volume, hydrated)) return drunk
    return stringResource(R.string.ds_counts_as, drunk, VolumeFormatter.format(hydrated, unit, locale))
}

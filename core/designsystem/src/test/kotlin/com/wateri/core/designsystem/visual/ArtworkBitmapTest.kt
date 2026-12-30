package com.wateri.core.designsystem.visual

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.wateri.core.designsystem.icon.DrinkPainter
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.icon.bitmap
import kotlin.math.abs
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.GraphicsMode

/** Exercise the raster paths used outside the app, including alpha and the clip on the water layer. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ArtworkBitmapTest {
    @Test
    fun `each sticker is distinct and the water level changes inside every body`() {
        val signatures = CharacterSilhouettes.ids.map { id ->
            val painter = CompanionPainter(id)
            val empty = painter.sticker(SIDE).pixels()
            val layers = listOf(FillLayer(Color(0xFF197DDF), 1f))
            val first = squareBitmap(SIDE) { painter.draw(this, 0.1f, layers, amplitude = 0f) }.pixels()
            val half = squareBitmap(SIDE) { painter.draw(this, 0.5f, layers) }.pixels()
            val full = squareBitmap(SIDE) { painter.draw(this, 1f, layers) }.pixels()
            val early = first.changedPixels(empty)
            val middle = half.changedPixels(empty)
            val all = full.changedPixels(empty)
            assertWithMessage("First pour for %s", id).that(early).isGreaterThan(5)
            assertWithMessage("Half full for %s", id).that(middle).isIn((all / 4)..(all * 4 / 5))
            assertThat(all).isGreaterThan(100)
            // The watery overlay never paints the transparent backdrop of a sticker.
            assertThat(empty.indices.any { empty[it] == 0 && full[it] != 0 }).isFalse()
            empty.contentHashCode()
        }
        assertThat(signatures).hasSize(24)
        assertThat(signatures).containsNoDuplicates()
    }

    @Test
    fun `each companion has a moving detail and a still pose`() {
        CharacterSilhouettes.ids.forEach { id ->
            val painter = CompanionPainter(id)
            fun pose(phase: Float) = squareBitmap(SIDE) {
                painter.draw(this, 0f, emptyList(), swing = phase)
            }.pixels()
            val still = pose(0f)
            val left = pose(-1f)
            val right = pose(1f)
            assertWithMessage("Motion for %s", id).that(left.changedPixels(right)).isGreaterThan(2)
            assertThat(pose(0f)).isEqualTo(still)
        }
    }

    @Test
    fun `each habitat renders in day and night colours and fills its entire frame`() {
        val residents = CharacterSilhouettes.ids.groupBy { CharacterSilhouettes.forId(it).habitat }
        assertThat(residents.keys).containsExactlyElementsIn(Habitat.entries)
        val signatures = residents.values.flatMap { ids ->
            listOf(false, true).map { night ->
                val scene = LagoonPainter(night, ids.first())
                val pixels = squareBitmap(SIDE) { scene.draw(this) }.pixels()
                assertThat(pixels.all { it ushr 24 == 255 }).isTrue()
                pixels.contentHashCode()
            }
        }
        assertThat(signatures).containsNoDuplicates()
    }

    @Test
    fun `all cup illustrations differ even with an identical drink colour`() {
        val signatures = WateriIcons.drinkKeys.map { key ->
            val pixels = DrinkPainter(key).bitmap(SIDE, Color(0xFF3498DB)).pixels()
            assertThat(pixels.count { it != 0 }).isGreaterThan(100)
            pixels.contentHashCode()
        }
        assertThat(signatures).hasSize(29)
        assertThat(signatures).containsNoDuplicates()
    }

    // Ignore anti-aliasing at the silhouette edge when measuring the visible part of the fill.
    private fun IntArray.changedPixels(before: IntArray): Int = indices.count { i ->
        val change = listOf(0, 8, 16).sumOf { shift ->
            abs(((this[i] shr shift) and 255) - ((before[i] shr shift) and 255))
        }
        change > 48
    }

    private fun Bitmap.pixels(): IntArray = IntArray(width * height).also {
        getPixels(it, 0, width, 0, 0, width, height)
    }

    private companion object {
        const val SIDE = 96
    }
}

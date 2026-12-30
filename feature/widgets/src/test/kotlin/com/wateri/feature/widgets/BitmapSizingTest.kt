package com.wateri.feature.widgets

import com.google.common.truth.Truth.assertThat
import com.wateri.feature.widgets.render.BitmapSizing
import com.wateri.feature.widgets.render.DpBox
import com.wateri.feature.widgets.render.PixelSize
import com.wateri.feature.widgets.render.RingRenderer
import com.wateri.feature.widgets.state.WidgetBand
import org.junit.Test

class BitmapSizingTest {
    @Test
    fun `dp box converts to pixels at the screen density`() {
        assertThat(BitmapSizing.pixels(DpBox(86f, 86f), density = 2.75f)).isEqualTo(PixelSize(237, 237))
    }

    @Test
    fun `large boxes are capped on the longer side keeping the aspect`() {
        val size = BitmapSizing.pixels(DpBox(400f, 200f), density = 3f)
        assertThat(size).isEqualTo(PixelSize(BitmapSizing.MAX_SIDE_PX, BitmapSizing.MAX_SIDE_PX / 2))
    }

    @Test
    fun `empty or negative boxes still give a 1x1 bitmap`() {
        assertThat(BitmapSizing.pixels(DpBox(0f, -10f), density = 3f)).isEqualTo(PixelSize(1, 1))
    }

    @Test
    fun `fit keeps the silhouette aspect inside the box`() {
        // A 100×240 character in a 150×180 dp area is height-bound.
        assertThat(BitmapSizing.fit(DpBox(150f, 180f), aspect = 100f / 240f)).isEqualTo(DpBox(75f, 180f))
        // A wide aspect in a tall box is width-bound.
        assertThat(BitmapSizing.fit(DpBox(100f, 300f), aspect = 2f)).isEqualTo(DpBox(100f, 50f))
        assertThat(BitmapSizing.fit(DpBox(100f, 0f), aspect = 1f)).isEqualTo(DpBox(0f, 0f))
    }

    @Test
    fun `ring arcs run end to end from twelve o'clock and stop at one turn`() {
        val arcs = RingRenderer.arcs(listOf(WidgetBand(1, 0.5f), WidgetBand(2, 0f), WidgetBand(3, 0.75f)))
        assertThat(arcs.map { it.start }).containsExactly(-90f, 90f).inOrder()
        assertThat(arcs.map { it.sweep }).containsExactly(180f, 180f).inOrder()
        assertThat(arcs.map { it.color }).containsExactly(1, 3).inOrder()
    }
}

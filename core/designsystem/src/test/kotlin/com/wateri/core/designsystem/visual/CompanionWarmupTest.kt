package com.wateri.core.designsystem.visual

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CompanionWarmupTest {
    @Test
    fun `warming up may race with the first drawing of the same companion`() {
        val pool = Executors.newFixedThreadPool(4)
        try {
            CharacterSilhouettes.ids.forEach { id ->
                val warm = List(2) { pool.submit { prewarmCompanion(id) } }
                val drawn = List(2) { pool.submit(Callable { CompanionPainter(id).sticker(48) }) }
                warm.forEach { it.get() }
                val expected = CompanionPainter(id).sticker(48)
                drawn.forEach { assertThat(it.get().sameAs(expected)).isTrue() }
            }
        } finally {
            pool.shutdownNow()
        }
    }
}

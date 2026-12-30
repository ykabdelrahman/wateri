package com.wateri.core.designsystem.visual

import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.appearance.DarkMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.GraphicsMode

/** The still parts of a live scene are kept as textures, so every input has to reach them when it changes. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CompanionTextureTest {
    @get:Rule
    val rule = createComposeRule()

    private data class Look(
        val level: Float = 0f,
        val color: Color = Color(0xFF197DDF),
        val mode: DarkMode = DarkMode.LIGHT,
        val id: CharacterId = CharacterId.DEFAULT,
        val side: Int = 160,
    )

    @Test
    fun `a changed scene matches one composed from scratch`() {
        var look by mutableStateOf(Look())
        var fresh by mutableIntStateOf(0)
        rule.setContent {
            WateriTheme(darkMode = look.mode) {
                key(fresh) {
                    Lagoon(Modifier.size(look.side.dp).testTag("scene"), character = look.id) {
                        WaterFillCharacter(
                            look.level,
                            listOf(FillLayer(look.color, 1f)),
                            Modifier.fillMaxSize(),
                            look.id,
                        )
                    }
                }
            }
        }
        var previous = capture()
        listOf(
            look.copy(level = 0.6f),
            look.copy(level = 0.6f, color = Color(0xFFFFAD62)),
            look.copy(level = 0.6f, mode = DarkMode.DARK),
            look.copy(level = 0.6f, id = CharacterId("animal0")),
            look.copy(level = 0.6f, side = 120),
            look.copy(level = 0f),
        ).forEach { next ->
            look = next
            val changed = capture()
            assertWithMessage("Repainted for %s", next).that(changed.sameAs(previous)).isFalse()
            fresh++
            val expected = capture()
            assertThat(changed.width).isEqualTo(expected.width)
            assertWithMessage("Up to date for %s", next).that(changed.distance(expected)).isAtMost(2)
            previous = changed
        }
    }

    private fun capture(): Bitmap {
        rule.waitForIdle()
        return rule.onNodeWithTag("scene").captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)
    }

    private fun Bitmap.distance(other: Bitmap): Int {
        val a = IntArray(width * height).also { getPixels(it, 0, width, 0, 0, width, height) }
        val b = IntArray(width * height).also { other.getPixels(it, 0, width, 0, 0, width, height) }
        return a.indices.maxOf { i ->
            listOf(0, 8, 16).maxOf { kotlin.math.abs(((a[i] shr it) and 255) - ((b[i] shr it) and 255)) }
        }
    }
}

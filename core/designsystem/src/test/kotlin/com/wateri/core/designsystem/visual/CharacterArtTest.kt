package com.wateri.core.designsystem.visual

import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.appearance.CharacterCategory
import com.wateri.core.model.appearance.CharacterId
import org.junit.Test

class CharacterArtTest {
    @Test
    fun `every id from existing profiles still selects a unique companion`() {
        val original = listOf(
            "female0", "female1", "female2", "female3", "male0", "male1", "male2", "male3",
            "beach0", "beach1", "beach2", "relaxed0", "relaxed1", "relaxed2",
            "business0", "business1", "business2", "animal0", "animal1", "animal2", "animal3",
            "robot0", "alien0", "bottle0",
        ).map(::CharacterId)
        assertThat(CharacterSilhouettes.ids).containsExactlyElementsIn(original)
        val masks = original.map { CharacterSilhouettes.forId(it).outline }
        assertThat(masks).containsNoDuplicates()
        assertThat(CharacterSilhouettes.forId(CharacterId("nope")))
            .isSameInstanceAs(CharacterSilhouettes.forId(CharacterId.DEFAULT))
    }

    @Test
    fun `every category has characters and ids are unique`() {
        assertThat(CharacterSilhouettes.ids).containsNoDuplicates()
        CharacterCategory.entries.forEach { assertThat(CharacterSilhouettes.inCategory(it)).isNotEmpty() }
        assertThat(CharacterSilhouettes.inCategory(CharacterCategory.STANDARD)).hasSize(8)
    }

    @Test
    fun `every water mask is closed and every plate parses`() {
        CharacterSilhouettes.ids.map(CharacterSilhouettes::forId).forEach { art ->
            val mask = PathParser().parsePathString(art.outline).toNodes()
            assertThat(mask.first()).isInstanceOf(PathNode.MoveTo::class.java)
            assertThat(mask.last()).isEqualTo(PathNode.Close)
            assertThat(art.coat).isNotEmpty()
            assertThat(art.front).isNotEmpty()
            (art.back + art.coat + art.front).forEach { layer ->
                assertThat(PathParser().parsePathString(layer.data).toNodes()).isNotEmpty()
            }
        }
    }

    @Test
    fun `the roster agrees with each companion's own art`() {
        CharacterSilhouettes.characters.forEach { character ->
            val art = CharacterSilhouettes.forId(character.id)
            assertThat(art.id).isEqualTo(character.id.value)
            assertThat(art.category).isEqualTo(character.category)
            // The coat is kept in textures, so it cannot blink or swing.
            assertThat(art.coat.all { it.still }).isTrue()
        }
    }

    @Test
    fun `slicing keeps the drawing order and only keeps longer still runs`() {
        CharacterSilhouettes.ids.map(CharacterSilhouettes::forId).forEach { art ->
            val steps = art.back + art.front
            val slices = slices(steps)
            assertThat(slices.flatMap { it.steps }).containsExactlyElementsIn(steps).inOrder()
            slices.filter { it.still }.forEach { slice ->
                assertThat(slice.steps.size).isAtLeast(3)
                assertThat(slice.steps.all { it.still }).isTrue()
            }
        }
    }
}

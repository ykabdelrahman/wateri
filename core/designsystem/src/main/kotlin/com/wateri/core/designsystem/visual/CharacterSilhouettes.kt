package com.wateri.core.designsystem.visual

import com.wateri.core.designsystem.visual.art.bundledArt
import com.wateri.core.designsystem.visual.art.bundledCharacters
import com.wateri.core.model.appearance.Character
import com.wateri.core.model.appearance.CharacterCategory
import com.wateri.core.model.appearance.CharacterId
import java.util.concurrent.ConcurrentHashMap

/** The keys stored in existing profiles survive the change from human figures to companions. */
object CharacterSilhouettes {
    private val loaded = ConcurrentHashMap<String, CharacterArt>()
    val characters: List<Character> = bundledCharacters
    val ids: List<CharacterId> = characters.map { it.id }

    fun inCategory(category: CharacterCategory): List<CharacterId> =
        characters.filter { it.category == category }.map { it.id }

    /** Loads only the companion asked for. Any thread may call this. */
    internal fun forId(id: CharacterId): CharacterArt {
        val key = if (id in ids) id else CharacterId.DEFAULT
        return loaded.computeIfAbsent(key.value) { bundledArt(key) }
    }
}

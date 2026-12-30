package com.wateri.core.designsystem.visual

import androidx.annotation.StringRes
import com.wateri.core.designsystem.R
import com.wateri.core.model.appearance.CharacterId

/** The name and the description are separate so a small tile can still have a useful spoken label. */
data class CompanionName(@param:StringRes val name: Int, @param:StringRes val kind: Int, val reaction: Reaction)

/** A brief response to a new drink. Portraits, stickers and widgets stay still. */
enum class Reaction { SPLASH, HEARTS, BUBBLES, STARS }

object CompanionNames {
    private val roster = mapOf(
        "female0" to CompanionName(R.string.ds_friend_whale, R.string.ds_kind_whale, Reaction.SPLASH),
        "female1" to CompanionName(R.string.ds_friend_axolotl, R.string.ds_kind_axolotl, Reaction.HEARTS),
        "female2" to CompanionName(R.string.ds_friend_turtle, R.string.ds_kind_turtle, Reaction.BUBBLES),
        "female3" to CompanionName(R.string.ds_friend_jelly, R.string.ds_kind_jelly, Reaction.STARS),
        "male0" to CompanionName(R.string.ds_friend_puffer, R.string.ds_kind_puffer, Reaction.BUBBLES),
        "male1" to CompanionName(R.string.ds_friend_shark, R.string.ds_kind_shark, Reaction.SPLASH),
        "male2" to CompanionName(R.string.ds_friend_octopus, R.string.ds_kind_octopus, Reaction.BUBBLES),
        "male3" to CompanionName(R.string.ds_friend_manta, R.string.ds_kind_manta, Reaction.SPLASH),
        "beach0" to CompanionName(R.string.ds_friend_crab, R.string.ds_kind_crab, Reaction.BUBBLES),
        "beach1" to CompanionName(R.string.ds_friend_coconut, R.string.ds_kind_coconut, Reaction.STARS),
        "beach2" to CompanionName(R.string.ds_friend_gull, R.string.ds_kind_gull, Reaction.SPLASH),
        "relaxed0" to CompanionName(R.string.ds_friend_frog, R.string.ds_kind_frog, Reaction.SPLASH),
        "relaxed1" to CompanionName(R.string.ds_friend_capybara, R.string.ds_kind_capybara, Reaction.HEARTS),
        "relaxed2" to CompanionName(R.string.ds_friend_otter, R.string.ds_kind_otter, Reaction.HEARTS),
        "business0" to CompanionName(R.string.ds_friend_lantern, R.string.ds_kind_lantern, Reaction.STARS),
        "business1" to CompanionName(R.string.ds_friend_squid, R.string.ds_kind_squid, Reaction.BUBBLES),
        "business2" to CompanionName(R.string.ds_friend_nautilus, R.string.ds_kind_nautilus, Reaction.STARS),
        "animal0" to CompanionName(R.string.ds_friend_kitten, R.string.ds_kind_kitten, Reaction.HEARTS),
        "animal1" to CompanionName(R.string.ds_friend_corgi, R.string.ds_kind_corgi, Reaction.HEARTS),
        "animal2" to CompanionName(R.string.ds_friend_penguin, R.string.ds_kind_penguin, Reaction.SPLASH),
        "animal3" to CompanionName(R.string.ds_friend_bear, R.string.ds_kind_bear, Reaction.HEARTS),
        "robot0" to CompanionName(R.string.ds_friend_diver, R.string.ds_kind_diver, Reaction.BUBBLES),
        "alien0" to CompanionName(R.string.ds_friend_comet, R.string.ds_kind_comet, Reaction.STARS),
        "bottle0" to CompanionName(R.string.ds_friend_bottle, R.string.ds_kind_bottle, Reaction.STARS),
    )

    fun find(id: CharacterId): CompanionName? = roster[id.value]

    operator fun get(id: CharacterId): CompanionName = find(id) ?: roster.getValue(CharacterId.DEFAULT.value)
}

package com.wateri.core.designsystem.visual

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/** A companion's original setting. Profiles only need to store the companion ID. */
internal enum class Habitat {
    COVE,
    POND,
    ISLAND,
    REEF,
    POLAR,
    ORBIT,
    ;

    val scene: Scenery
        get() = when (this) {
            COVE -> cove
            POND -> pond
            ISLAND -> island
            REEF -> reef
            POLAR -> polar
            ORBIT -> orbit
        }
}

internal class Scenery(
    val day: WaterPalette,
    val night: WaterPalette,
    val shore: List<Detail>,
    val foreground: List<Detail>,
)

internal class WaterPalette(mist: Long, shallows: Long, middle: Long, deep: Long) {
    val horizon = Color(mist)
    val water = listOf(Color(shallows), Color(middle), Color(deep))
}

/** Two inks for the same silhouette. Parsed once when the corresponding place is first visited. */
internal class Detail(day: Long, night: Long, path: String) {
    private val sunlit = Color(day)
    private val moonlit = Color(night)
    private val shape = vectorPath(path)

    fun draw(scope: DrawScope, night: Boolean) = scope.drawPath(shape, if (night) moonlit else sunlit)
}

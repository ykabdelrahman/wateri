package com.wateri.core.designsystem.visual

import androidx.compose.ui.graphics.drawscope.DrawScope

/** Everything that can change between two frames of a companion. */
internal class Pose {
    var progress = 0f
    var layers: List<FillLayer> = emptyList()
    var phase = 0f
    var tilt = 0f
    var amplitude = 0f
    var blink = 0f
    var swing = 0f
    val filled get() = progress > 0f && layers.isNotEmpty()
}

/** One entry of a companion's drawing order, back to front. */
internal interface DrawStep {
    /** Looks the same in every pose, apart from [Pose.filled]. */
    val still: Boolean
    val paths: Int

    fun draw(scope: DrawScope, pose: Pose)
}

/** The coat, liquid or gloss, clipped to the body. Always worth a texture of its own if [still]. */
internal class BodyStep(override val still: Boolean, private val paint: DrawScope.(Pose) -> Unit) : DrawStep {
    override val paths = MIN_STILL_PATHS

    override fun draw(scope: DrawScope, pose: Pose) = scope.paint(pose)
}

/** Neighbouring steps that can share one texture, or that are drawn on every frame. */
internal class Slice(val still: Boolean, val steps: List<DrawStep>)

/** Splits the drawing order without changing it. One or two still paths are cheaper to draw than to keep. */
internal fun slices(steps: List<DrawStep>): List<Slice> {
    val runs = mutableListOf<MutableList<DrawStep>>()
    steps.forEach { step ->
        if (runs.lastOrNull()?.last()?.still == step.still) runs.last() += step else runs += mutableListOf(step)
    }
    return runs.map { run -> Slice(run.first().still && run.sumOf { it.paths } >= MIN_STILL_PATHS, run) }
}

private const val MIN_STILL_PATHS = 3

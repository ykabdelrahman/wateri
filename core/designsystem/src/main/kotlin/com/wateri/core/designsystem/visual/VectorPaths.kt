package com.wateri.core.designsystem.visual

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.PathParser
import java.util.concurrent.ConcurrentHashMap

private val decoded = ConcurrentHashMap<String, Path>()

/**
 * Decodes each distinct shape once. A fill and its ink line, and every surface that shows the same art, share
 * one path, so callers must not change it. Any thread may call this.
 */
internal fun vectorPath(data: String): Path =
    decoded.computeIfAbsent(data) { PathParser().parsePathString(it).toPath() }

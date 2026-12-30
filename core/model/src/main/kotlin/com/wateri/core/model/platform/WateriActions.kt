package com.wateri.core.model.platform

/** Broadcast actions shared across modules (sent package-local with `setPackage`). */
object WateriActions {
    /** A drink was logged outside the UI (notification quick-log); widgets and open screens refresh. */
    const val DRINK_LOGGED = "com.wateri.action.DRINK_LOGGED"
}

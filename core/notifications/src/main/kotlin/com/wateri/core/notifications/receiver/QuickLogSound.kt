package com.wateri.core.notifications.receiver

/**
 * The in-app "pour" feedback after a drink is logged from a reminder's cup button. It is a UI sound, not a
 * notification sound, so `:app` binds it to the design system's sound player (assistance-sonification usage);
 * [QuickLogReceiver] only calls it when the "Sounds" setting is on.
 */
fun interface QuickLogSound {
    fun play()

    companion object {
        val NONE = QuickLogSound { }
    }
}

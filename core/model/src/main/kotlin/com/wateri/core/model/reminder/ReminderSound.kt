package com.wateri.core.model.reminder

/**
 * The reminder notification sound. Eight tones ship with the app (synthesised by
 * `tools/notifications/gen_notification_sounds.sh`); [SYSTEM_DEFAULT] plays the phone's notification tone and
 * [SILENT] makes no sound (it can still vibrate). [key] is what DataStore and backups store: never rename one.
 */
enum class ReminderSound(val key: String) {
    DROPLET("droplet"),
    TWO_DROPS("two_drops"),
    BUBBLES("bubbles"),
    STREAM("stream"),
    GLASS_BELL("glass_bell"),
    CHIME("chime"),
    MARIMBA("marimba"),
    PING("ping"),
    SYSTEM_DEFAULT("system"),
    SILENT("silent"),
    ;

    /** True for the tones bundled with the app. */
    val isBundled: Boolean get() = this != SYSTEM_DEFAULT && this != SILENT

    companion object {
        /** New installs and stored values from before the catalogue existed (null) use this tone. */
        val DEFAULT = DROPLET

        val BUNDLED: List<ReminderSound> = entries.filter { it.isBundled }

        /**
         * Reads a stored key. The ids of the old picker (the in-app UI sounds) map to the nearest tone; null, blank
         * and unknown values (an old or foreign backup) map to [DEFAULT], so a stored value never points at nothing.
         */
        fun fromKey(key: String?): ReminderSound {
            if (key.isNullOrBlank()) return DEFAULT
            entries.firstOrNull { it.key == key }?.let { return it }
            return LEGACY[key] ?: DEFAULT
        }

        private val LEGACY = mapOf(
            "sound_pour" to DROPLET,
            "sound_splash" to DROPLET,
            "sound_win" to CHIME,
            "sound_click" to PING,
            "sound_undo" to PING,
        )
    }
}

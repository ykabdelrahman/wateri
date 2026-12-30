package com.wateri.core.designsystem.sound

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.runtime.staticCompositionLocalOf
import com.wateri.core.designsystem.R

/** The app's short UI sounds (synthesized, own work under the MIT licence; see `tools/designsystem/gen_sounds.py`). */
enum class WateriSound(@param:RawRes val res: Int, @param:StringRes val nameRes: Int) {
    /** Logging a drink. */
    POUR(R.raw.sound_pour, R.string.ds_sound_pour),

    /** Logging from a notification / widget, or reaching the goal's last step. */
    SPLASH(R.raw.sound_splash, R.string.ds_sound_splash),

    /** Achievement unlocked, daily goal reached. */
    WIN(R.raw.sound_win, R.string.ds_sound_win),

    /** Menu open/close and other small confirmations. */
    CLICK(R.raw.sound_click, R.string.ds_sound_click),

    /** Undoing the last log. */
    UNDO(R.raw.sound_undo, R.string.ds_sound_undo),
}

/**
 * Plays [WateriSound]s. Implementations must be cheap to call from click handlers and must respect the
 * user's "Sounds" setting themselves, so call sites can just `play(...)`.
 */
interface SoundPlayer {
    fun play(sound: WateriSound)

    /** Frees native resources; the player is unusable afterwards. */
    fun release()

    /** Silent player for previews, tests and when sounds are unavailable. */
    object None : SoundPlayer {
        override fun play(sound: WateriSound) = Unit

        override fun release() = Unit
    }
}

/** Provided by the app root (backed by [SoundPoolSoundPlayer]); defaults to silence. */
val LocalSoundPlayer = staticCompositionLocalOf<SoundPlayer> { SoundPlayer.None }

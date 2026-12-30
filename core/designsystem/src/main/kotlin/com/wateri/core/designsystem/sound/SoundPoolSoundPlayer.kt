package com.wateri.core.designsystem.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.util.concurrent.ConcurrentHashMap

/**
 * [SoundPlayer] on a [SoundPool]. Creating it is free; [load] opens the pool and all five sounds (they're tiny) and
 * belongs on a background thread. A sound requested before it finished loading is skipped rather than delayed: late
 * feedback is worse than none. [enabled] is read on every call so the "Sounds" toggle applies instantly.
 */
class SoundPoolSoundPlayer(
    context: Context,
    private val enabled: () -> Boolean = { true },
    private val volume: Float = 0.6f,
) : SoundPlayer {
    private val appContext = context.applicationContext
    private val loaded = ConcurrentHashMap.newKeySet<Int>()

    @Volatile
    private var sounds: Sounds? = null
    private var released = false

    /** Does nothing when already loaded or released. */
    @Synchronized
    fun load() {
        if (sounds != null || released) return
        val pool = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .build()
        pool.setOnLoadCompleteListener { _, sampleId, status -> if (status == 0) loaded += sampleId }
        sounds = Sounds(pool, WateriSound.entries.associateWith { pool.load(appContext, it.res, 1) })
    }

    override fun play(sound: WateriSound) {
        if (!enabled()) return
        val current = sounds ?: return
        val id = current.ids[sound] ?: return
        if (id in loaded) current.pool.play(id, volume, volume, 1, 0, 1f)
    }

    @Synchronized
    override fun release() {
        released = true
        loaded.clear()
        sounds?.pool?.release()
        sounds = null
    }

    private class Sounds(val pool: SoundPool, val ids: Map<WateriSound, Int>)
}

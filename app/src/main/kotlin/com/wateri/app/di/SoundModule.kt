package com.wateri.app.di

import android.content.Context
import com.wateri.core.common.coroutines.DispatcherProvider
import com.wateri.core.designsystem.sound.SoundPlayer
import com.wateri.core.designsystem.sound.SoundPoolSoundPlayer
import com.wateri.core.designsystem.sound.WateriSound
import com.wateri.core.domain.repository.SettingsRepository
import com.wateri.core.notifications.receiver.QuickLogSound
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * One app-wide [SoundPlayer]; the "Sounds" setting is mirrored into a flag the player reads on every call.
 * The notification quick-log "pour" goes through the same player ([QuickLogSound]).
 */
@Module
@InstallIn(SingletonComponent::class)
object SoundModule {
    @Provides
    @Singleton
    fun soundPlayer(
        @ApplicationContext context: Context,
        settings: SettingsRepository,
        dispatchers: DispatcherProvider,
    ): SoundPlayer {
        val enabled = AtomicBoolean(true)
        val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
        settings.observe()
            .onEach { enabled.set(it.soundsEnabled) }
            .launchIn(scope)
        // The activity injects this while it starts, so opening the audio files must not happen here.
        return SoundPoolSoundPlayer(context, enabled = enabled::get).also { scope.launch { it.load() } }
    }

    @Provides
    fun quickLogSound(player: SoundPlayer): QuickLogSound = QuickLogSound { player.play(WateriSound.POUR) }
}

package com.wateri

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wateri.app.MainUiState
import com.wateri.app.MainViewModel
import com.wateri.app.WateriApp
import com.wateri.app.shortcuts.ShortcutIntents
import com.wateri.app.shortcuts.ShortcutToken
import com.wateri.app.startup.AppStartup
import com.wateri.app.startup.LanguageRefresh
import com.wateri.app.startup.SplashGate
import com.wateri.core.common.locale.AppLocales
import com.wateri.core.designsystem.haptics.ProvideWateriHaptics
import com.wateri.core.designsystem.sound.LocalSoundPlayer
import com.wateri.core.designsystem.sound.SoundPlayer
import com.wateri.core.designsystem.theme.WateriTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject
    lateinit var soundPlayer: SoundPlayer

    @Inject
    lateinit var shortcutToken: ShortcutToken

    @Inject
    lateinit var languageRefresh: LanguageRefresh

    @Inject
    lateinit var startup: AppStartup

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Keep the system launch window until the first screen is complete, so no half-empty frame is ever shown.
        val gate = SplashGate()
        splash.setKeepOnScreenCondition { gate.isHolding }
        // The system's own exit fades to blank and then wipes the page in. Home is already drawn underneath, so show it.
        splash.setOnExitAnimationListener { screen ->
            screen.view.animate().alpha(0f).setDuration(SPLASH_FADE_MS).withEndAction(screen::remove).start()
        }
        // A language picked in the system's App languages screen may need Latin digits added.
        AppLocales.restore(this)
        languageRefresh.onActivityCreated(this)
        // Only a fresh launch carries a new shortcut; a restored activity already handled its intent.
        if (savedInstanceState == null) viewModel.onShortcut(ShortcutIntents.parse(intent, shortcutToken::value))
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val settings = (state as? MainUiState.Ready)?.settings ?: return@setContent
            WateriTheme(themeId = settings.themeId, darkMode = settings.darkMode) {
                val dark = WateriTheme.colors.isDark
                DisposableEffect(dark) {
                    val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
                    enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                    onDispose {}
                }
                CompositionLocalProvider(LocalSoundPlayer provides soundPlayer) {
                    ProvideWateriHaptics(enabled = settings.hapticsEnabled) {
                        val shortcut by viewModel.shortcutEvent.collectAsStateWithLifecycle()
                        WateriApp(
                            onboardingCompleted = settings.onboardingCompleted,
                            shortcutEvent = shortcut,
                            onShortcutHandled = viewModel::onShortcutHandled,
                            onContentReady = {
                                gate.release()
                                startup.onContentReady()
                            },
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.onShortcut(ShortcutIntents.parse(intent, shortcutToken::value))
    }

    private companion object {
        const val SPLASH_FADE_MS = 120L
    }
}

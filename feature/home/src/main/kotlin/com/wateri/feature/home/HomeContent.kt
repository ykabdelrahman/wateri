package com.wateri.feature.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.component.PillButton
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.sky
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.drink.Cup
import com.wateri.feature.home.component.CharacterHero
import com.wateri.feature.home.component.DailyAmount
import com.wateri.feature.home.component.GridHome
import com.wateri.feature.home.component.HeroScrollColumn
import com.wateri.feature.home.component.HomeHeader
import com.wateri.feature.home.component.QuickCups
import com.wateri.feature.home.component.RingHero
import com.wateri.feature.home.component.SummaryBar
import com.wateri.feature.home.component.TrayAndLog

data class HomeActions(
    val onLogCup: (Cup) -> Unit = {},
    val onOpenOtherDrinks: () -> Unit = {},
    val onEditLog: (Long) -> Unit = {},
    val onOpenCharacters: () -> Unit = {},
    val onOpenReminders: () -> Unit = {},
    val onOpenCups: () -> Unit = {},
    val onFixExactAlarms: () -> Unit = {},
    val onFixBattery: () -> Unit = {},
    val onDismissReminderBanner: () -> Unit = {},
)

@Composable
fun HomeContent(
    state: HomeUiState,
    tiltDegrees: () -> Float,
    actions: HomeActions,
    modifier: Modifier = Modifier,
    notice: @Composable () -> Unit = {},
) {
    val colors = WateriTheme.colors
    if (state.loading) {
        // Only the header: no amounts, cups or hero until they are true.
        Box(
            modifier.fillMaxSize().background(colors.sky).statusBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            HomeHeader(
                state,
                actions,
                Modifier.widthIn(max = 640.dp).padding(horizontal = WateriTheme.spacing.screen),
            )
        }
        return
    }
    BoxWithConstraints(modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.TopCenter) {
        val split = maxWidth >= 940.dp || (maxWidth >= 560.dp && maxWidth > maxHeight)
        Crossfade(
            state.layout,
            Modifier.widthIn(max = if (split) 1040.dp else 640.dp).fillMaxSize(),
            WateriTheme.motion.standard(),
            label = "homeLayout",
        ) { layout ->
            if (layout == HomeLayout.GRID) {
                Box(Modifier.fillMaxSize().statusBarsPadding(), contentAlignment = Alignment.TopCenter) {
                    GridHome(
                        state = state,
                        onLogCup = actions.onLogCup,
                        onOpenOtherDrinks = actions.onOpenOtherDrinks,
                        onEditLog = actions.onEditLog,
                        onOpenCups = actions.onOpenCups,
                        header = { HomeHeader(state, actions) },
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    )
                    notice()
                }
            } else {
                val ring = layout == HomeLayout.RING
                Row(Modifier.fillMaxSize()) {
                    HeroScrollColumn(
                        top = {
                            HomeHeader(state, actions, Modifier.padding(horizontal = WateriTheme.spacing.screen))
                            if (!ring) DailyAmount(state, compact = split)
                        },
                        hero = {
                            if (ring) {
                                RingHero(state, Modifier.fillMaxSize())
                            } else {
                                CharacterHero(state, tiltDegrees, actions.onOpenCharacters, Modifier.fillMaxSize())
                            }
                        },
                        bottom = { if (!split) DrinkTray(state, actions) },
                        notice = notice,
                        modifier = Modifier.weight(1f).fillMaxHeight().background(colors.sky).statusBarsPadding(),
                        minHeroHeight = when {
                            ring -> 280.dp
                            split -> 170.dp
                            else -> 200.dp
                        },
                    )
                    if (split) {
                        Box(
                            Modifier.weight(1f).fillMaxHeight().background(colors.card).statusBarsPadding(),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (this@BoxWithConstraints.maxHeight >= 600.dp) {
                                TrayAndLog(state, actions.onEditLog) {
                                    DrinkTray(state, actions, horizontalPadding = 0.dp)
                                }
                            } else {
                                Column(Modifier.verticalScroll(rememberScrollState())) { DrinkTray(state, actions) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrinkTray(state: HomeUiState, actions: HomeActions, horizontalPadding: Dp = WateriTheme.spacing.screen) {
    val colors = WateriTheme.colors
    Column(
        Modifier.fillMaxWidth().background(colors.card, WateriTheme.shapes.sheet)
            .padding(horizontal = horizontalPadding)
            .padding(top = 18.dp, bottom = 12.dp),
    ) {
        SummaryBar(state)
        QuickCups(state.cups, state.unit, actions.onLogCup, actions.onOpenCups)
        PillButton(
            text = stringResource(R.string.home_add_drink),
            onClick = actions.onOpenOtherDrinks,
            leadingIcon = WateriIcons.Ui.add,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        )
    }
}

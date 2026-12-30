package com.wateri.feature.onboarding.step

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wateri.core.designsystem.R as DesignR
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.CompanionTile
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.model.appearance.CharacterId
import com.wateri.feature.onboarding.R

@Composable
internal fun RemindersIllustration(modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    Lagoon(modifier.clip(WateriTheme.shapes.large)) {
        Column(
            Modifier.align(Alignment.Center).padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Friend(CharacterId("beach2"), Modifier.widthIn(max = 208.dp).fillMaxWidth())
            }
            WateriCard {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        painterResource(DesignR.drawable.ui_bell),
                        null,
                        Modifier.size(
                            44.dp,
                        ).background(colors.primaryContainer, WateriTheme.shapes.circle).padding(10.dp),
                        tint = colors.primary,
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.onboarding_example_title),
                            style = WateriTheme.typography.titleSmall,
                            color = colors.text,
                        )
                        Text(
                            stringResource(R.string.onboarding_value_reminders_notification),
                            style = WateriTheme.typography.bodySmall,
                            color = colors.textMuted,
                        )
                    }
                }
            }
        }
    }
}

private val friends = listOf("female0", "female1", "relaxed1", "animal1").map(::CharacterId)

@Composable
internal fun TrackingIllustration(
    selected: CharacterId,
    onChoose: (CharacterId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Crossfade(
            selected,
            Modifier.weight(1f).fillMaxWidth().clip(WateriTheme.shapes.large),
            WateriTheme.motion.standard(),
            label = "partner",
        ) { id ->
            Lagoon(Modifier.fillMaxSize(), character = id) {
                Friend(
                    id,
                    Modifier.align(Alignment.Center).padding(12.dp).widthIn(max = 216.dp).fillMaxWidth(),
                    0.38f,
                )
            }
        }
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            friends.forEach { id ->
                CompanionTile(id, id == selected, { onChoose(id) }, Modifier.weight(1f))
            }
        }
    }
}

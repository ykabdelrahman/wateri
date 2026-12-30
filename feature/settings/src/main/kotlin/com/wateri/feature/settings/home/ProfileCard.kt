package com.wateri.feature.settings.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.component.WateriCard
import com.wateri.core.designsystem.icon.WateriIcons
import com.wateri.core.designsystem.theme.WateriTheme
import com.wateri.core.designsystem.visual.Lagoon
import com.wateri.core.designsystem.visual.WaterFillCharacter
import com.wateri.core.model.profile.Profile
import com.wateri.feature.settings.R
import com.wateri.feature.settings.component.Decorative

@Composable
internal fun ProfileCard(profile: Profile, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = WateriTheme.colors
    WateriCard(modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Lagoon(Modifier.size(92.dp, 86.dp).clip(WateriTheme.shapes.medium), character = profile.characterId) {
                Decorative(Modifier.align(Alignment.Center)) {
                    WaterFillCharacter(
                        progress = 0f,
                        layers = emptyList(),
                        character = profile.characterId,
                        idleWave = false,
                        modifier = Modifier.fillMaxWidth(0.9f),
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (profile.name.isNotBlank()) {
                    Text(
                        stringResource(R.string.settings_section_profile),
                        style = WateriTheme.typography.labelSmall,
                        color = colors.primary,
                    )
                }
                Text(
                    profile.name.ifBlank { stringResource(R.string.settings_profile_unnamed) },
                    style = WateriTheme.typography.title,
                    color = colors.text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    stringResource(
                        R.string.settings_profile_goal,
                        VolumeFormatter.format(profile.goal, profile.volumeUnit),
                    ),
                    style = WateriTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
            }
            Icon(painterResource(WateriIcons.Ui.chevronRight), null, Modifier.size(18.dp), tint = colors.textMuted)
        }
    }
}

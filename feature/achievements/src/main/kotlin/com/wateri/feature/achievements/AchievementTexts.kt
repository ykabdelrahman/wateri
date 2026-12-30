package com.wateri.feature.achievements

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.wateri.core.common.format.VolumeFormatter
import com.wateri.core.designsystem.achievement.AchievementCopy
import com.wateri.core.designsystem.achievement.AchievementText
import com.wateri.core.domain.achievement.AchievementRules
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit

/** [AchievementCopy] with barrel volumes in litres (barrels are hundreds of litres). */
@Composable
internal fun achievementText(id: AchievementId): AchievementText {
    val locale = LocalConfiguration.current.locales[0]
    return AchievementCopy.text(id) { barrels ->
        VolumeFormatter.format(Milliliters(barrels * AchievementRules.BARREL_ML), VolumeUnit.L, locale)
    }
}

package com.wateri.core.designsystem.achievement

import com.google.common.truth.Truth.assertThat
import com.wateri.core.model.achievement.AchievementId
import org.junit.Test

class AchievementBadgesTest {
    @Test
    fun `every achievement has a distinct badge`() {
        val arts = AchievementId.entries.map(AchievementBadges::forId)
        assertThat(arts.toSet()).hasSize(AchievementId.entries.size)
    }

    @Test
    fun `counted badges carry their threshold as the numeral`() {
        assertThat(AchievementBadges.forId(AchievementId.BARREL_20).numeral).isEqualTo("20")
        assertThat(AchievementBadges.forId(AchievementId.GOAL_DAYS_90).numeral).isEqualTo("90")
        assertThat(AchievementBadges.forId(AchievementId.ANNIVERSARY_11).numeral).isEqualTo("11")
        assertThat(AchievementBadges.forId(AchievementId.ANNIVERSARY_11).wreath).isTrue()
        assertThat(AchievementBadges.forId(AchievementId.FIRST_DRINK).numeral).isNull()
    }
}

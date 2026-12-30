package com.wateri.feature.home

import com.google.common.truth.Truth.assertThat
import com.wateri.feature.home.banner.BannerDismissal
import com.wateri.feature.home.banner.ReminderBanner
import com.wateri.feature.home.banner.ReminderBannerMapper
import java.time.Instant
import org.junit.Test

class ReminderBannerMapperTest {
    private val now = Instant.parse("2026-10-23T10:00:00Z")

    private fun map(exact: Boolean = true, battery: Boolean = true, dismissal: BannerDismissal? = null) =
        ReminderBannerMapper.map(exact, battery, dismissal, now)

    @Test
    fun `healthy reminders show no banner`() {
        assertThat(map()).isNull()
    }

    @Test
    fun `each problem gets its own fix`() {
        assertThat(map(exact = false)).isEqualTo(ReminderBanner(exactAlarmsOff = true, batteryOptimised = false))
        assertThat(map(battery = false)).isEqualTo(ReminderBanner(exactAlarmsOff = false, batteryOptimised = true))
        assertThat(
            map(exact = false, battery = false),
        ).isEqualTo(ReminderBanner(exactAlarmsOff = true, batteryOptimised = true))
    }

    @Test
    fun `dismissing hides the same problems for a day`() {
        val key = map(exact = false)!!.problemKey
        assertThat(map(exact = false, dismissal = BannerDismissal(now.minusSeconds(23 * 3600), key))).isNull()
    }

    @Test
    fun `they come back after a day if still there`() {
        val key = map(exact = false)!!.problemKey
        assertThat(map(exact = false, dismissal = BannerDismissal(now.minusSeconds(24 * 3600), key))).isNotNull()
    }

    @Test
    fun `a new problem shows the banner even inside the snooze`() {
        val key = map(exact = false)!!.problemKey
        val banner = map(exact = false, battery = false, dismissal = BannerDismissal(now.minusSeconds(60), key))
        assertThat(banner).isEqualTo(ReminderBanner(exactAlarmsOff = true, batteryOptimised = true))
        assertThat(map(battery = false, dismissal = BannerDismissal(now.minusSeconds(60), key))).isNotNull()
    }

    @Test
    fun `fixing the problem hides it even without dismissing`() {
        assertThat(map(dismissal = BannerDismissal(now.minusSeconds(48 * 3600), "exact"))).isNull()
    }
}

package com.wateri.feature.home

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.hydration.DailyProgress
import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.appearance.HomeLayout
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.unit.Milliliters
import java.time.Instant
import org.junit.Test

class HomeProgressMapperTest {
    private val goal = Milliliters(2_000.0)

    private fun log(minute: Int, ml: Double, typeId: Long, hex: String) = DrinkLog(
        id = minute.toLong(),
        loggedAt = Instant.parse("2026-10-21T08:00:00Z").plusSeconds(minute * 60L),
        volume = Milliliters(ml),
        hydrated = Milliliters(ml),
        drinkTypeId = typeId,
        cupName = "Cup",
        cupIcon = "glass",
        cupColorHex = hex,
        hydrationFactor = HydrationFactor.WATER,
        source = DrinkLogSource.APP,
    )

    private val logs = listOf(
        log(0, 500.0, 3, "#3498db"),
        log(1, 250.0, 2, "#f5a623"),
        log(2, 250.0, 3, "#3498db"),
    )

    @Test
    fun `progress is clamped for visuals but percent is not`() {
        val over = DailyProgress.of(logs + log(3, 2_000.0, 3, "#3498db"), goal)
        val state = HomeProgressMapper.map(over, AppSettings(), ProfileDefaults.PROFILE, emptyList())
        assertThat(state.progress).isEqualTo(1f)
        assertThat(state.percent).isEqualTo(150)
        assertThat(state.isGoalReached).isTrue()
        assertThat(state.remaining).isEqualTo(Milliliters.ZERO)
    }

    @Test
    fun `summary numbers come from the day`() {
        val state = HomeProgressMapper.map(
            DailyProgress.of(logs, goal),
            AppSettings(),
            ProfileDefaults.PROFILE,
            emptyList(),
        )
        assertThat(state.loading).isFalse()
        assertThat(state.total).isEqualTo(Milliliters(1_000.0))
        assertThat(state.percent).isEqualTo(50)
        assertThat(state.progress).isEqualTo(0.5f)
        assertThat(state.remaining).isEqualTo(Milliliters(1_000.0))
    }

    @Test
    fun `group fill by type stacks one band per drink type in first-drink order`() {
        val bands = HomeProgressMapper.bands(logs, AppSettings(colorFill = true, groupFillByType = true))
        assertThat(bands).containsExactly(FillBand("#3498db", 0.75f), FillBand("#f5a623", 0.25f)).inOrder()
    }

    @Test
    fun `colour fill without grouping keeps time order`() {
        val bands = HomeProgressMapper.bands(logs, AppSettings(colorFill = true, groupFillByType = false))
        assertThat(bands).containsExactly(
            FillBand("#3498db", 0.5f),
            FillBand("#f5a623", 0.25f),
            FillBand("#3498db", 0.25f),
        ).inOrder()
    }

    @Test
    fun `colour fill off is a single water band`() {
        assertThat(HomeProgressMapper.bands(logs, AppSettings(colorFill = false))).containsExactly(FillBand(null, 1f))
    }

    @Test
    fun `an empty day has no bands`() {
        assertThat(HomeProgressMapper.bands(emptyList(), AppSettings())).isEmpty()
    }

    @Test
    fun `settings and cups flow through`() {
        val cups = DefaultCups.all + DefaultCups.all.first().copy(id = 9, orderIndex = 9)
        val settings =
            AppSettings(homeLayout = HomeLayout.RING, waterFillTilt = false, shakeToUndo = true, showCalendar = false)
        val state = HomeProgressMapper.map(
            DailyProgress.of(emptyList(), goal),
            settings,
            ProfileDefaults.PROFILE,
            cups.reversed(),
        )
        assertThat(state.layout).isEqualTo(HomeLayout.RING)
        assertThat(state.tiltEnabled).isFalse()
        assertThat(state.shakeToUndo).isTrue()
        assertThat(state.showCalendar).isFalse()
        assertThat(
            state.cups.map {
                it.orderIndex
            },
        ).isEqualTo(cups.map { it.orderIndex }.sorted().take(HomeUiState.MAX_PICKER_CUPS))
    }

    @Test
    fun `water fill tilt is on only for the character layout`() {
        fun tilt(layout: HomeLayout, on: Boolean = true) = HomeProgressMapper.map(
            DailyProgress.of(emptyList(), goal),
            AppSettings(homeLayout = layout, waterFillTilt = on),
            ProfileDefaults.PROFILE,
            emptyList(),
        ).tiltEnabled
        assertThat(tilt(HomeLayout.CHARACTER)).isTrue()
        assertThat(tilt(HomeLayout.CHARACTER, on = false)).isFalse()
        assertThat(tilt(HomeLayout.RING)).isFalse()
        assertThat(tilt(HomeLayout.GRID)).isFalse()
    }

    @Test
    fun `the loading state does not ask for the accelerometer`() {
        // W6: with Ring chosen, Home briefly registered the sensor before the settings had loaded.
        assertThat(HomeUiState().tiltEnabled).isFalse()
    }
}

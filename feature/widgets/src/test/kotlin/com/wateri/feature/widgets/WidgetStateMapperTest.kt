package com.wateri.feature.widgets

import androidx.compose.ui.graphics.toArgb
import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.theme.WateriThemes
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.hydration.DailyProgress
import com.wateri.core.domain.profile.ProfileDefaults
import com.wateri.core.model.appearance.AppSettings
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.appearance.DarkMode
import com.wateri.core.model.appearance.ThemeId
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.drink.DrinkLogSource
import com.wateri.core.model.drink.HydrationFactor
import com.wateri.core.model.profile.Profile
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.feature.widgets.state.WidgetBand
import com.wateri.feature.widgets.state.WidgetStateMapper
import java.time.Instant
import java.util.Locale
import org.junit.Test

class WidgetStateMapperTest {
    private val goal = Milliliters(2_000.0)
    private val profile = ProfileDefaults.PROFILE.copy(goal = goal, characterId = CharacterId("robot0"))
    private val water = WateriThemes.OCEAN.water.toArgb()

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
        source = DrinkLogSource.WIDGET,
    )

    private val logs = listOf(log(0, 500.0, 3, "#3498db"), log(1, 250.0, 2, "#f5a623"), log(2, 250.0, 3, "#3498db"))

    private fun map(
        dayLogs: List<DrinkLog> = logs,
        settings: AppSettings = AppSettings(),
        unitProfile: Profile = profile,
    ) = WidgetStateMapper.map(DailyProgress.of(dayLogs, goal), settings, unitProfile, DefaultCups.all, Locale.US)

    @Test
    fun `formats total, goal and remaining in the user's unit`() {
        val state = map()
        assertThat(state.total).isEqualTo("1,000 ml")
        assertThat(state.goal).isEqualTo("2,000 ml")
        assertThat(state.remaining).isEqualTo("1,000 ml")
        assertThat(state.percent).isEqualTo(50)
        assertThat(state.progress).isEqualTo(0.5f)
        assertThat(state.character).isEqualTo(CharacterId("robot0"))

        val litres = map(unitProfile = profile.copy(volumeUnit = VolumeUnit.L))
        assertThat(litres.total).isEqualTo("1 L")
    }

    @Test
    fun `progress is clamped for visuals but percent is not`() {
        val state = map(dayLogs = logs + log(3, 2_000.0, 3, "#3498db"))
        assertThat(state.progress).isEqualTo(1f)
        assertThat(state.percent).isEqualTo(150)
        assertThat(state.goalReached).isTrue()
        assertThat(state.remaining).isEqualTo("0 ml")
    }

    @Test
    fun `empty day has no water`() {
        val state = map(dayLogs = emptyList())
        assertThat(state.bands).isEmpty()
        assertThat(state.ringSegments).isEmpty()
        assertThat(state.progress).isEqualTo(0f)
    }

    @Test
    fun `group fill by type gives one band per drink type and ring arcs scale by progress`() {
        val state = map(settings = AppSettings(colorFill = true, groupFillByType = true))
        assertThat(state.bands).containsExactly(
            WidgetBand(0xFF3498DB.toInt(), 0.75f),
            WidgetBand(0xFFF5A623.toInt(), 0.25f),
        ).inOrder()
        assertThat(state.ringSegments.map { it.fraction }).containsExactly(0.375f, 0.125f).inOrder()
    }

    @Test
    fun `colour fill off is a single water band`() {
        val state = map(settings = AppSettings(colorFill = false))
        assertThat(state.bands).containsExactly(WidgetBand(water, 1f))
    }

    @Test
    fun `cups are the first four active cups in order`() {
        val state = map()
        val expected = DefaultCups.all.filterNot { it.isArchived }.sortedBy { it.orderIndex }.take(4)
        assertThat(state.cups.map { it.id }).isEqualTo(expected.map { it.id })
        assertThat(state.cups.first().volume).isEqualTo("${expected.first().volume.value.toInt()} ml")
    }

    @Test
    fun `theme follows the chosen accent and dark mode`() {
        val state = map(settings = AppSettings(themeId = ThemeId("coral"), darkMode = DarkMode.DARK))
        val darkCoral = WateriThemes.colors(WateriThemes.CORAL, dark = true)
        assertThat(state.theme.resolve(systemNight = false).card).isEqualTo(darkCoral.card.toArgb())
        assertThat(state.theme.resolve(systemNight = false).primary).isEqualTo(darkCoral.primary.toArgb())

        val system = map(settings = AppSettings(darkMode = DarkMode.SYSTEM)).theme
        assertThat(system.resolve(systemNight = true)).isEqualTo(system.dark)
        assertThat(system.resolve(systemNight = false)).isEqualTo(system.light)
    }
}

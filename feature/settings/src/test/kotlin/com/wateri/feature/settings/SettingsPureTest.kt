package com.wateri.feature.settings

import com.google.common.truth.Truth.assertThat
import com.wateri.core.designsystem.visual.CharacterSilhouettes
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.appearance.CharacterId
import com.wateri.core.model.reminder.ReminderSound
import com.wateri.core.model.unit.Milliliters
import com.wateri.core.model.unit.VolumeUnit
import com.wateri.core.model.unit.WeightUnit
import com.wateri.feature.settings.drinks.DrinkGroup
import com.wateri.feature.settings.drinks.DrinkGroups
import com.wateri.feature.settings.general.UnitPreview
import com.wateri.feature.settings.home.SettingsEntry
import com.wateri.feature.settings.home.SettingsSearch
import com.wateri.feature.settings.profile.CharacterCatalog
import com.wateri.feature.settings.reminders.ReminderTimes
import com.wateri.feature.settings.reminders.SoundLabels
import java.time.LocalTime
import java.util.Locale
import org.junit.Test

class SettingsPureTest {
    @Test
    fun `unit preview shows the goal in every volume unit`() {
        val preview = UnitPreview.volumes(Milliliters(2_700.0), Locale.US).toMap()
        assertThat(
            preview.keys,
        ).containsExactly(VolumeUnit.ML, VolumeUnit.L, VolumeUnit.US_OZ, VolumeUnit.UK_OZ).inOrder()
        assertThat(preview.getValue(VolumeUnit.ML)).isEqualTo("2,700 ml")
        assertThat(preview.getValue(VolumeUnit.L)).isEqualTo("2.7 L")
        assertThat(preview.getValue(VolumeUnit.US_OZ)).startsWith("91.3")
        assertThat(preview.getValue(VolumeUnit.UK_OZ)).startsWith("95")
    }

    @Test
    fun `unit preview converts the weight`() {
        val preview = UnitPreview.weights(70.2, Locale.US).toMap()
        assertThat(preview.getValue(WeightUnit.KG)).startsWith("70.2")
        assertThat(preview.getValue(WeightUnit.LB)).startsWith("154.8")
    }

    @Test
    fun `search matches every word of the query in the title`() {
        val titles = mapOf(SettingsEntry.WEEK_START to "Week start", SettingsEntry.DAY_RESET to "Day reset time")
        val title = { entry: SettingsEntry -> titles[entry] ?: entry.name }
        assertThat(SettingsSearch.filter("  ", title)).hasSize(SettingsEntry.entries.size)
        assertThat(SettingsSearch.filter("week", title)).containsExactly(SettingsEntry.WEEK_START)
        assertThat(SettingsSearch.filter("reset TIME", title)).containsExactly(SettingsEntry.DAY_RESET)
        assertThat(SettingsSearch.filter("xyz", title)).isEmpty()
    }

    @Test
    fun `profile card stays for its title or the user's name`() {
        assertThat(SettingsSearch.showsProfile("", "Profile", "omar")).isTrue()
        assertThat(SettingsSearch.showsProfile("prof", "Profile", "omar")).isTrue()
        assertThat(SettingsSearch.showsProfile("OM", "Profile", "omar")).isTrue()
        assertThat(SettingsSearch.showsProfile("units", "Profile", "omar")).isFalse()
    }

    @Test
    fun `every seeded drink lands in a named group`() {
        val groups = DrinkCatalog.pickable(DrinkCatalog.all).associateWith(DrinkGroups::of)
        assertThat(groups.filterValues { it == DrinkGroup.OTHER }.keys.map { it.name }).containsExactly("Soup", "Honey")
        assertThat(DrinkGroups.of(DrinkCatalog.byName("Latte")!!)).isEqualTo(DrinkGroup.COFFEE)
        assertThat(DrinkGroups.of(DrinkCatalog.byName("Virgin Mojito")!!)).isEqualTo(DrinkGroup.JUICE)
        assertThat(DrinkGroups.group(DrinkCatalog.all).first().first).isEqualTo(DrinkGroup.WATER)
    }

    @Test
    fun `custom reminder picker opens at the next full hour`() {
        assertThat(ReminderTimes.nextFullHour(LocalTime.of(9, 0))).isEqualTo(LocalTime.of(10, 0))
        assertThat(ReminderTimes.nextFullHour(LocalTime.of(14, 37))).isEqualTo(LocalTime.of(15, 0))
        assertThat(ReminderTimes.nextFullHour(LocalTime.of(23, 40))).isEqualTo(LocalTime.MIDNIGHT)
    }

    @Test
    fun `every bundled character has its own spoken name`() {
        val names = CharacterSilhouettes.characters.map { CharacterCatalog.name(it.id) }
        assertThat(names).doesNotContain(null)
        assertThat(names.toSet()).hasSize(CharacterSilhouettes.characters.size)
        assertThat(CharacterCatalog.name(CharacterId("unknown9"))).isNull()
    }

    @Test
    fun `every reminder sound has its own name`() {
        val names = ReminderSound.entries.map { SoundLabels.nameRes(it) }
        assertThat(names.toSet()).hasSize(ReminderSound.entries.size)
    }
}

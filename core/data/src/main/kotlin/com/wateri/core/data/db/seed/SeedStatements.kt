package com.wateri.core.data.db.seed

import com.wateri.core.data.db.entity.CupEntity
import com.wateri.core.data.db.entity.DrinkTypeEntity
import com.wateri.core.data.db.entity.ReminderEntity
import com.wateri.core.data.mapper.toEntity
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.model.reminder.ReminderDefaults

/** One parameterised SQL insert. */
class SeedStatement(val sql: String, val args: Array<Any?>)

/**
 * First-run rows: the 59 drink types (the retired alcoholic ones archived, see `DrinkCatalog`), the 4 default cups and the 16 default static reminder slots
 * (8 enabled, 8 visible-but-disabled). Pure so it can be unit-tested; executed by [DatabaseSeeder].
 */
object SeedStatements {
    fun all(): List<SeedStatement> = drinkTypes() + cups() + reminders()

    fun drinkTypes(): List<SeedStatement> = DrinkCatalog.all.map { it.toEntity() }.map { t ->
        insert(
            DrinkTypeEntity.TABLE,
            "id" to t.id, "name" to t.name, "icon" to t.icon, "colorHex" to t.colorHex,
            "hydrationFactor" to t.hydrationFactor, "caffeineMgPer100ml" to t.caffeineMgPer100ml,
            "isActive" to t.isActive.asInt(), "orderIndex" to t.orderIndex, "isCustom" to t.isCustom.asInt(),
            "isArchived" to t.isArchived.asInt(),
        )
    }

    fun cups(): List<SeedStatement> = DefaultCups.all.map { it.toEntity() }.map { c ->
        insert(
            CupEntity.TABLE,
            "id" to c.id, "orderIndex" to c.orderIndex, "name" to c.name, "volumeMl" to c.volumeMl,
            "icon" to c.icon, "colorHex" to c.colorHex, "drinkTypeId" to c.drinkTypeId,
            "hydrationFactor" to c.hydrationFactor, "isArchived" to c.isArchived.asInt(),
        )
    }

    fun reminders(): List<SeedStatement> {
        val enabled = ReminderDefaults.STATIC_TIMES.map { it to true }
        val disabled = ReminderDefaults.DISABLED_STATIC_TIMES.map { it to false }
        return (enabled + disabled).sortedBy { it.first }.map { (time, isEnabled) ->
            insert(
                ReminderEntity.TABLE,
                "timeOfDaySeconds" to time.toSecondOfDay(),
                "isEnabled" to isEnabled.asInt(),
                "isDefault" to 1,
            )
        }
    }

    private fun insert(table: String, vararg columns: Pair<String, Any?>): SeedStatement {
        val names = columns.joinToString(", ") { "`${it.first}`" }
        val marks = columns.joinToString(", ") { "?" }
        return SeedStatement(
            "INSERT OR IGNORE INTO `$table` ($names) VALUES ($marks)",
            columns.map {
                it.second
            }.toTypedArray(),
        )
    }

    private fun Boolean.asInt() = if (this) 1 else 0
}

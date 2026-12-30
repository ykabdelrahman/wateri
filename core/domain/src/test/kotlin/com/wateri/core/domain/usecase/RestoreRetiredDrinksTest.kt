package com.wateri.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.testing.UseCaseFixture
import com.wateri.core.domain.testing.cup
import com.wateri.core.domain.testing.drinkLog
import com.wateri.core.model.drink.HydrationFactor
import kotlinx.coroutines.test.runTest
import org.junit.Test

/** Old backups (made before alcohol was retired and factors were capped) restore under today's rules. */
class RestoreRetiredDrinksTest {
    private val f = UseCaseFixture()
    private val backup = BackupUseCase(
        f.profiles,
        f.settings,
        f.reminders,
        f.cups,
        f.drinkTypes,
        f.logs,
        f.achievements,
        f.codec,
        f.clock,
    )
    private val restore = RestoreUseCase(
        f.profiles,
        f.settings,
        f.reminders,
        f.cups,
        f.drinkTypes,
        f.logs,
        f.achievements,
        f.codec,
        f.scheduler,
        f.transactions,
    )

    private val beer = DrinkCatalog.byId(16)!!.copy(isActive = true, isArchived = false)
    private val oldMilk = DrinkCatalog.byId(11)!!.copy(hydrationFactor = HydrationFactor(1.2))

    private suspend fun oldBackup(): String {
        val current = f.codec.decode(backup())
        val types = current.drinkTypes.map {
            when (it.id) {
                beer.id -> beer
                oldMilk.id -> oldMilk
                else -> it
            }
        }
        val cups = listOf(
            cup(id = 1, name = "Pint", drinkTypeId = 16, factor = 0.9, volume = 500.0),
            cup(id = 2, name = "Milk", drinkTypeId = 11, factor = 1.2),
        )
        val logs = listOf(drinkLog(id = 1, volume = 500.0, factor = 0.9, drinkTypeId = 16, cupName = "Pint"))
        return f.codec.encode(current.copy(drinkTypes = types, cups = cups, logs = logs))
    }

    @Test
    fun `retired drink types come back inactive and archived`() = runTest {
        restore(oldBackup())

        val restored = f.drinkTypes.get(16)!!
        assertThat(restored.isActive).isFalse()
        assertThat(restored.isArchived).isTrue()
        assertThat(DrinkCatalog.pickable(f.drinkTypes.rows.value).map { it.id }).doesNotContain(16L)
    }

    @Test
    fun `cups on retired drinks are archived and factors above one are capped`() = runTest {
        restore(oldBackup())

        assertThat(f.cups.get(1)!!.isArchived).isTrue()
        assertThat(f.cups.get(2)!!.hydrationFactor.value).isEqualTo(1.0)
        assertThat(f.drinkTypes.get(11)!!.hydrationFactor.value).isEqualTo(1.0)
    }

    @Test
    fun `history logs are restored untouched`() = runTest {
        restore(oldBackup())

        val log = f.logs.rows.value.single()
        assertThat(log.drinkTypeId).isEqualTo(16L)
        assertThat(log.hydrationFactor.value).isEqualTo(0.9)
        assertThat(log.hydrated.value).isEqualTo(450.0)
    }

    @Test
    fun `trace alcohol drinks from an older backup are retired too`() = runTest {
        val current = f.codec.decode(oldBackup())
        val kvassId = 30L
        val types = current.drinkTypes.map {
            if (it.id in DrinkCatalog.TRACE_ALCOHOL_IDS) it.copy(isActive = true, isArchived = false) else it
        }
        val kvassCup = cup(id = 3, name = "Kvass", drinkTypeId = kvassId, factor = 1.0)
        restore(f.codec.encode(current.copy(drinkTypes = types, cups = current.cups + kvassCup)))

        DrinkCatalog.TRACE_ALCOHOL_IDS.forEach {
            val restored = f.drinkTypes.get(it)!!
            assertThat(restored.isActive).isFalse()
            assertThat(restored.isArchived).isTrue()
        }
        assertThat(f.cups.get(3)!!.isArchived).isTrue()
    }

    @Test
    fun `a backup whose only cup was alcohol never leaves zero active cups`() = runTest {
        val current = f.codec.decode(oldBackup())
        val token = f.codec.encode(current.copy(cups = current.cups.take(1)))

        restore(token)

        assertThat(f.cups.getActive()).isNotEmpty()
        assertThat(f.cups.getActive().none { it.drinkTypeId in DrinkCatalog.RETIRED_IDS }).isTrue()
    }
}

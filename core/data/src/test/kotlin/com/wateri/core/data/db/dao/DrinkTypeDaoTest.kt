package com.wateri.core.data.db.dao

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.data.db.WateriDatabase
import com.wateri.core.data.db.entity.DrinkTypeEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DrinkTypeDaoTest {
    private val db: WateriDatabase = inMemoryDatabase()
    private val dao = db.drinkTypeDao()

    @After
    fun close() = db.close()

    @Test
    fun `an unreferenced custom drink is deleted`() = runTest {
        dao.upsert(type(id = 70, custom = true))

        assertThat(dao.removeCustom(70)).isFalse()
        assertThat(dao.get(70)).isNull()
    }

    @Test
    fun `a custom drink a log points at is archived and made inactive`() = runTest {
        dao.upsert(type(id = 70, custom = true))
        db.drinkLogDao().insert(logEntity(loggedAt = 1_000).copy(drinkTypeId = 70))

        assertThat(dao.removeCustom(70)).isTrue()
        val kept = dao.get(70)!!
        assertThat(kept.isArchived).isTrue()
        assertThat(kept.isActive).isFalse()
        assertThat(dao.observeActive().first()).isEmpty()
        assertThat(dao.observeAll().first().map { it.id }).containsExactly(70L)
    }

    @Test
    fun `a custom drink a cup points at is archived`() = runTest {
        dao.upsert(type(id = 70, custom = true))
        db.cupDao().upsert(cupEntity("Mug", orderIndex = 0).copy(drinkTypeId = 70))

        assertThat(dao.removeCustom(70)).isTrue()
        assertThat(dao.get(70)?.isArchived).isTrue()
    }

    @Test
    fun `seeded drinks are never removed`() = runTest {
        dao.upsert(type(id = 3, custom = false))

        dao.removeCustom(3)
        assertThat(dao.get(3)?.isArchived).isFalse()
        assertThat(dao.get(3)?.isActive).isTrue()
    }

    private fun type(id: Long, custom: Boolean) = DrinkTypeEntity(
        id = id,
        name = "Drink $id",
        icon = "glass",
        colorHex = "#2196F3",
        hydrationFactor = 1.0,
        caffeineMgPer100ml = 0.0,
        isActive = true,
        orderIndex = 0,
        isCustom = custom,
    )
}

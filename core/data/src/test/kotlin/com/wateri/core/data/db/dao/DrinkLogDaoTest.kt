package com.wateri.core.data.db.dao

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.data.db.WateriDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DrinkLogDaoTest {
    private val db: WateriDatabase = inMemoryDatabase()
    private val dao = db.drinkLogDao()

    @After
    fun close() = db.close()

    @Test
    fun `insert returns the row id and get reads it back`() = runTest {
        val id = dao.insert(logEntity(loggedAt = 1_000))

        assertThat(dao.get(id)).isEqualTo(logEntity(loggedAt = 1_000, id = id))
    }

    @Test
    fun `day window is inclusive, ordered and skips archived logs`() = runTest {
        dao.insert(logEntity(loggedAt = 3_000))
        dao.insert(logEntity(loggedAt = 1_000))
        dao.insert(logEntity(loggedAt = 2_000, archived = true))
        dao.insert(logEntity(loggedAt = 5_001))

        val day = dao.observeBetween(1_000, 5_000).first()

        assertThat(day.map { it.loggedAt }).containsExactly(1_000L, 3_000L).inOrder()
    }

    @Test
    fun `totals sum hydration inside the window only and are zero for an empty day`() = runTest {
        dao.insert(logEntity(loggedAt = 1_000, hydrated = 250.0))
        dao.insert(logEntity(loggedAt = 2_000, hydrated = 330.5))
        dao.insert(logEntity(loggedAt = 2_500, hydrated = 999.0, archived = true))
        dao.insert(logEntity(loggedAt = 9_000, hydrated = 500.0))

        assertThat(dao.sumHydratedBetween(0, 5_000)).isEqualTo(580.5)
        assertThat(dao.sumHydratedBetween(10_000, 20_000)).isEqualTo(0.0)
    }

    @Test
    fun `lastLoggedAt ignores archived logs and is null when empty`() = runTest {
        assertThat(dao.lastLoggedAt()).isNull()
        dao.insert(logEntity(loggedAt = 1_000))
        dao.insert(logEntity(loggedAt = 4_000, archived = true))

        assertThat(dao.lastLoggedAt()).isEqualTo(1_000L)
    }

    @Test
    fun `update changes the row in place`() = runTest {
        val id = dao.insert(logEntity(loggedAt = 1_000, hydrated = 250.0))
        dao.update(logEntity(loggedAt = 1_500, hydrated = 400.0, id = id))

        assertThat(dao.get(id)?.hydratedMl).isEqualTo(400.0)
        assertThat(dao.get(id)?.loggedAt).isEqualTo(1_500L)
    }

    @Test
    fun `archive hides a log from day queries but keeps the row`() = runTest {
        val id = dao.insert(logEntity(loggedAt = 1_000))
        dao.archive(id)

        assertThat(dao.observeBetween(0, 5_000).first()).isEmpty()
        assertThat(dao.get(id)?.isArchived).isTrue()
    }

    @Test
    fun `deleteAll removes every row`() = runTest {
        dao.insert(logEntity(loggedAt = 1_000))
        dao.insert(logEntity(loggedAt = 2_000, archived = true))
        dao.deleteAll()

        assertThat(dao.get(1)).isNull()
        assertThat(dao.sumHydratedBetween(0, Long.MAX_VALUE)).isEqualTo(0.0)
    }
}

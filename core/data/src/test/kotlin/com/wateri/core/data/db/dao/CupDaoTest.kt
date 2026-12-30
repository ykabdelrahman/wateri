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
class CupDaoTest {
    private val db: WateriDatabase = inMemoryDatabase()
    private val dao = db.cupDao()

    @After
    fun close() = db.close()

    @Test
    fun `upsert inserts with a new id, then updates in place`() = runTest {
        val id = dao.upsert(cupEntity("Glass", orderIndex = 0))
        assertThat(id).isGreaterThan(0L)

        assertThat(dao.upsert(cupEntity("Big glass", orderIndex = 0, id = id))).isEqualTo(-1L)
        assertThat(dao.get(id)?.name).isEqualTo("Big glass")
    }

    @Test
    fun `active cups are ordered by orderIndex and exclude archived ones`() = runTest {
        dao.upsert(cupEntity("Bottle", orderIndex = 2))
        dao.upsert(cupEntity("Glass", orderIndex = 0))
        dao.upsert(cupEntity("Old mug", orderIndex = 1, archived = true))

        assertThat(dao.getActive().map { it.name }).containsExactly("Glass", "Bottle").inOrder()
        assertThat(dao.observeActive().first().map { it.name }).containsExactly("Glass", "Bottle").inOrder()
    }

    @Test
    fun `reorder rewrites orderIndex in the given order`() = runTest {
        val a = dao.upsert(cupEntity("A", orderIndex = 0))
        val b = dao.upsert(cupEntity("B", orderIndex = 1))
        val c = dao.upsert(cupEntity("C", orderIndex = 2))

        dao.reorder(listOf(c, a, b))

        assertThat(dao.getActive().map { it.name }).containsExactly("C", "A", "B").inOrder()
    }

    @Test
    fun `archive keeps the row but removes it from the active list`() = runTest {
        val id = dao.upsert(cupEntity("Glass", orderIndex = 0))
        dao.archive(id)

        assertThat(dao.getActive()).isEmpty()
        assertThat(dao.get(id)?.isArchived).isTrue()
    }
}

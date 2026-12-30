package com.wateri.core.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.wateri.core.data.db.WateriDatabase
import com.wateri.core.data.db.dao.cupEntity
import com.wateri.core.data.db.dao.inMemoryDatabase
import com.wateri.core.data.db.dao.logEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

/** The restore relies on this: writes made inside [RoomTransactionRunner.run] vanish when the block throws. */
@RunWith(AndroidJUnit4::class)
class RoomTransactionRunnerTest {
    private val db: WateriDatabase = inMemoryDatabase()
    private val runner = RoomTransactionRunner(db)

    @After
    fun close() = db.close()

    @Test
    fun `a failing block rolls every write back`(): Unit = runBlocking {
        db.drinkLogDao().insert(logEntity(loggedAt = 1_000, hydrated = 400.0))
        db.cupDao().upsert(cupEntity("Glass", orderIndex = 0))

        assertThrows(IllegalStateException::class.java) {
            runBlocking {
                runner.run {
                    db.drinkLogDao().deleteAll()
                    db.drinkLogDao().insert(logEntity(loggedAt = 2_000, hydrated = 999.0))
                    db.cupDao().upsert(cupEntity("Mug", orderIndex = 1))
                    error("restore failed part-way")
                }
            }
        }

        assertThat(db.drinkLogDao().sumHydratedBetween(0, 10_000)).isEqualTo(400.0)
        assertThat(db.cupDao().getActive().map { it.name }).containsExactly("Glass")
    }

    @Test
    fun `a successful block commits and returns its value`(): Unit = runBlocking {
        val id = runner.run { db.drinkLogDao().insert(logEntity(loggedAt = 1_000)) }

        assertThat(db.drinkLogDao().get(id)).isNotNull()
    }
}

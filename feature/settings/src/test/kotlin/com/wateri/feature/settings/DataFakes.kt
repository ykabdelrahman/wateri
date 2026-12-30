package com.wateri.feature.settings

import com.wateri.core.domain.backup.BackupCodec
import com.wateri.core.domain.backup.BackupFormatException
import com.wateri.core.domain.backup.BackupSnapshot
import com.wateri.core.domain.repository.AchievementRepository
import com.wateri.core.domain.repository.DrinkLogRepository
import com.wateri.core.domain.repository.TransactionRunner
import com.wateri.core.model.achievement.Achievement
import com.wateri.core.model.achievement.AchievementId
import com.wateri.core.model.drink.DrinkLog
import com.wateri.core.model.unit.Milliliters
import com.wateri.feature.settings.data.SettingsDocuments
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeDrinkLogRepository : DrinkLogRepository {
    val rows = MutableStateFlow<List<DrinkLog>>(emptyList())
    private var nextId = 1L

    override fun observeLogsForDay(day: LocalDate): Flow<List<DrinkLog>> = rows

    override fun observeLogsBetween(from: Instant, to: Instant): Flow<List<DrinkLog>> =
        rows.map { list -> list.filter { !it.loggedAt.isBefore(from) && !it.loggedAt.isAfter(to) } }

    override suspend fun lastLoggedAt(): Instant? = rows.value.maxOfOrNull { it.loggedAt }

    override suspend fun totalHydratedForDay(day: LocalDate): Milliliters = Milliliters.ZERO

    override suspend fun get(id: Long): DrinkLog? = rows.value.firstOrNull { it.id == id }

    override suspend fun insert(log: DrinkLog): Long {
        val id = nextId++
        rows.value = rows.value + log.copy(id = id)
        return id
    }

    override suspend fun update(log: DrinkLog) = Unit

    override suspend fun archive(id: Long) = Unit

    override suspend fun deleteAll() {
        rows.value = emptyList()
    }
}

class FakeAchievementRepository : AchievementRepository {
    private val rows = MutableStateFlow<Map<AchievementId, Achievement>>(emptyMap())

    override fun observeAll(): Flow<List<Achievement>> = rows.map { map ->
        AchievementId.entries.map {
            map[it]
                ?: Achievement(it)
        }
    }

    override suspend fun getAll(): List<Achievement> = AchievementId.entries.map { rows.value[it] ?: Achievement(it) }

    /** Makes [upsert] throw, like a database write failing part-way through a restore. */
    var failUpserts = false

    override suspend fun upsert(achievement: Achievement) {
        check(!failUpserts) { "write failed" }
        rows.value = rows.value + (achievement.id to achievement)
    }
}

/** Runs the block directly (no rollback); restore tests here only check how failures are reported. */
class DirectTransactionRunner : TransactionRunner {
    override suspend fun <T> run(block: suspend () -> T): T = block()
}

/** Keeps the snapshot in memory; any text other than [VALID] fails to decode, like a non-backup file. */
class FakeBackupCodec : BackupCodec {
    private var last: BackupSnapshot? = null

    override fun encode(snapshot: BackupSnapshot): String {
        last = snapshot
        return VALID
    }

    override fun decode(text: String): BackupSnapshot =
        if (text == VALID) checkNotNull(last) else throw BackupFormatException("not a backup")

    companion object {
        const val VALID = "{wateri-backup}"
    }
}

/** Documents as an in-memory map; [failing] makes every call throw like a revoked SAF uri. */
class FakeDocuments : SettingsDocuments {
    val files = mutableMapOf<String, String>()
    var failing = false

    override suspend fun write(uri: String, text: String) {
        if (failing) throw IOException("gone")
        files[uri] = text
    }

    override suspend fun read(uri: String): String {
        if (failing) throw IOException("gone")
        return files[uri] ?: throw IOException("missing")
    }

    override suspend fun shareable(fileName: String, text: String): String {
        files["share/$fileName"] = text
        return "content://share/$fileName"
    }

    override suspend fun deleteShared(prefix: String) {
        files.keys.removeAll { it.startsWith("share/$prefix") }
    }
}

package com.wateri.core.domain.testing

import com.wateri.core.domain.backup.BackupCodec
import com.wateri.core.domain.backup.BackupFormatException
import com.wateri.core.domain.backup.BackupSnapshot
import com.wateri.core.domain.drink.DefaultCups
import com.wateri.core.domain.drink.DrinkCatalog
import com.wateri.core.domain.usecase.EvaluateAchievementsUseCase
import com.wateri.core.domain.usecase.LogDrinkUseCase

/** All fakes wired together, seeded like a fresh install. */
class UseCaseFixture {
    val clock = TestClock()
    val profiles = FakeProfileRepository()
    val settings = FakeSettingsRepository()
    val logs = FakeDrinkLogRepository { profiles.state.value.dayStartAt }
    val cups = FakeCupRepository(DefaultCups.all)
    val drinkTypes = FakeDrinkTypeRepository(DrinkCatalog.all)
    val achievements = FakeAchievementRepository()
    val reminders = FakeReminderRepository()
    val scheduler = FakeReminderScheduler()
    val codec = InMemoryBackupCodec()
    val transactions =
        FakeTransactionRunner(logs.rows, cups.rows, drinkTypes.rows, achievements.rows, reminders.statics)

    val evaluateAchievements = EvaluateAchievementsUseCase(logs, profiles, cups, settings, achievements, clock)
    val logDrink = LogDrinkUseCase(logs, profiles, evaluateAchievements, scheduler, clock)
}

/** Keeps snapshots in a map keyed by a token string, so use-case tests need no JSON. */
class InMemoryBackupCodec : BackupCodec {
    private val store = mutableMapOf<String, BackupSnapshot>()

    override fun encode(snapshot: BackupSnapshot): String = "backup-${store.size}".also { store[it] = snapshot }

    override fun decode(text: String): BackupSnapshot =
        store[text] ?: throw BackupFormatException("unknown token $text")
}

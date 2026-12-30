package com.wateri.core.data.backup

import com.wateri.core.data.datastore.AppSettingsDto
import com.wateri.core.data.datastore.ProfileDto
import com.wateri.core.data.datastore.ReminderSettingsDto
import kotlinx.serialization.Serializable

/** On-disk backup format (`wateri_backup.json`). Bump [version] and keep old fields decodable when changing it. */
@Serializable
data class BackupDto(
    val app: String = APP_MARKER,
    val version: Int,
    val exportedAt: String,
    val profile: ProfileDto,
    val appSettings: AppSettingsDto,
    val reminderSettings: ReminderSettingsDto,
    val staticReminders: List<ReminderDto> = emptyList(),
    val cups: List<CupDto> = emptyList(),
    val drinkTypes: List<DrinkTypeDto> = emptyList(),
    val logs: List<DrinkLogDto> = emptyList(),
    val achievements: List<AchievementDto> = emptyList(),
) {
    companion object {
        const val APP_MARKER = "wateri"
    }
}

@Serializable
data class ReminderDto(val id: Long, val time: String, val isEnabled: Boolean, val isDefault: Boolean)

@Serializable
data class CupDto(
    val id: Long,
    val orderIndex: Int,
    val name: String,
    val volumeMl: Double,
    val icon: String,
    val colorHex: String,
    val drinkTypeId: Long,
    val hydrationFactor: Double,
    val isArchived: Boolean = false,
)

@Serializable
data class DrinkTypeDto(
    val id: Long,
    val name: String,
    val icon: String,
    val colorHex: String,
    val hydrationFactor: Double,
    val caffeineMgPer100ml: Double = 0.0,
    val isActive: Boolean,
    val orderIndex: Int,
    val isCustom: Boolean,
    /** Absent in backups made before custom drinks could be deleted. */
    val isArchived: Boolean = false,
)

@Serializable
data class DrinkLogDto(
    val id: Long,
    val loggedAt: String,
    val volumeMl: Double,
    val hydratedMl: Double,
    val drinkTypeId: Long,
    val cupName: String,
    val cupIcon: String,
    val cupColorHex: String,
    val hydrationFactor: Double,
    val source: String = "APP",
    val notes: String? = null,
    val isArchived: Boolean = false,
    /** Added in backup version 2. */
    val goalAtLogMl: Double? = null,
)

@Serializable
data class AchievementDto(val id: String, val unlockedAt: String? = null, val progress: Float = 0f)

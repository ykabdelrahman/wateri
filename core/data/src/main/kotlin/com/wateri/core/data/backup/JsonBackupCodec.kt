package com.wateri.core.data.backup

import com.wateri.core.data.datastore.WateriJson
import com.wateri.core.data.datastore.toDto
import com.wateri.core.data.datastore.toModel
import com.wateri.core.domain.backup.BackupCodec
import com.wateri.core.domain.backup.BackupFormatException
import com.wateri.core.domain.backup.BackupSnapshot
import java.time.Instant
import javax.inject.Inject

/** JSON [BackupCodec]. Decoding validates the marker and version and maps every failure to [BackupFormatException]. */
class JsonBackupCodec @Inject constructor() : BackupCodec {
    override fun encode(snapshot: BackupSnapshot): String = WateriJson.encodeToString(
        BackupDto.serializer(),
        BackupDto(
            version = snapshot.version,
            exportedAt = snapshot.exportedAt.toString(),
            profile = snapshot.profile.toDto(),
            appSettings = snapshot.appSettings.toDto(),
            reminderSettings = snapshot.reminderSettings.toDto(),
            staticReminders = snapshot.staticReminders.map { it.toDto() },
            cups = snapshot.cups.map { it.toDto() },
            drinkTypes = snapshot.drinkTypes.map { it.toDto() },
            logs = snapshot.logs.map { it.toDto() },
            achievements = snapshot.achievements.map { it.toDto() },
        ),
    )

    override fun decode(text: String): BackupSnapshot {
        val dto = try {
            WateriJson.decodeFromString(BackupDto.serializer(), text)
        } catch (e: IllegalArgumentException) {
            throw BackupFormatException("Not a Wateri backup", e)
        }
        if (dto.app != BackupDto.APP_MARKER) throw BackupFormatException("Not a Wateri backup")
        if (dto.version !in 1..BackupSnapshot.CURRENT_VERSION) {
            throw BackupFormatException("Unsupported backup version ${dto.version}")
        }
        return try {
            BackupSnapshot(
                version = dto.version,
                exportedAt = Instant.parse(dto.exportedAt),
                profile = dto.profile.toModel(),
                appSettings = dto.appSettings.toModel(),
                reminderSettings = dto.reminderSettings.toModel(),
                staticReminders = dto.staticReminders.map { it.toModel() },
                cups = dto.cups.map { it.toModel() },
                drinkTypes = dto.drinkTypes.map { it.toModel() },
                logs = dto.logs.map { it.toModel() },
                achievements = dto.achievements.mapNotNull { it.toModelOrNull() },
            )
        } catch (e: RuntimeException) {
            throw BackupFormatException("Backup contains invalid values: ${e.message}", e)
        }
    }
}

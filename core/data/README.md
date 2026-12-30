# :core:data

Owned by session S1. Implements the `:core:domain` repository contracts; only `:app` (and tests) depend on it.

| Area | Content |
|---|---|
| `db` | Room `wateri.db` v2 (`DatabaseMigrations`; v2 adds `drink_log.goalAtLogMl`): `drink_log`, `cup`, `drink_type`, `reminder`, `achievement`. Schemas exported to `schemas/`. |
| `db/seed` | `SeedStatements` (59 drink types, 4 default cups, 16 default static reminder slots) run by `DatabaseSeeder` in `onCreate`. |
| `datastore` | One Preferences DataStore (`wateri_settings`) holding `Profile`, `AppSettings`, `ReminderSettings` as JSON (`JsonPreference`). Unreadable values fall back to defaults. |
| `repository` | `Room*Repository` / `DataStore*Repository` implementations. Day queries respect `Profile.dayStartAt`; ranges are inclusive. |
| `backup` | `JsonBackupCodec` (`BackupCodec` impl, versioned, marker `"app":"wateri"`). CSV lives in domain (`backup.CsvExporter/CsvImporter`). |
| `di` | `DataModule` binds all repositories, `BackupCodec` and `QuickLogHandler`; `DatabaseModule` provides the DB, DAOs, DataStore and the domain's `java.time.Clock` (adapting `AppClock`). |

Tests are JVM unit tests of mappers, codecs and seed rows (no Robolectric in the catalog); DAOs are kept thin.

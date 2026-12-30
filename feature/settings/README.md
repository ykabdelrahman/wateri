# :feature:settings

The Settings tab uses the shared controls in `:core:designsystem`, the repositories and use cases
in `:core:domain`, and the permission helpers and sound previews in `:core:notifications`.

## Wiring
`NavGraphBuilder.settingsScreen(onNavigate, onBack, onOpenDesignGallery)` registers all routes below.
`:app` passes `navController::navigate`, `popBackStack` and the debug `DesignGalleryRoute` (reached from
Settings › Advanced › Design gallery). `SettingsRoute` is the tab's route.

| Route | Screen |
|---|---|
| `SettingsRoute` | Home: search, profile card, Notifications, Cups, Appearance, General, Data (Reset data last), About |
| `ProfileRoute`, `CharacterSelectionRoute` | Name, gender, weight ruler, activity, climate, manual/suggested goal; a companion gallery with empty, half-full and full previews |
| `RemindersRoute` | Master switch, type sheet, STATIC slots / INTERVAL window / WATER_LEVEL checkpoints preview |
| `ReminderMessagesRoute`, `ReminderWeekDaysRoute`, `ReminderAdvancedRoute` | Companion sticker and personalised message preview, week days, stop at 100 % / snooze / summary |
| `NotificationSoundsRoute`, `NotificationPermissionRoute` | Bundled `notif_*` sounds with waveform previews, notification and exact alarm status |
| `MyCupsRoute`, `EditCupRoute(cupId)` | Reminder button preview, tap or drag to reorder, edit/add (`EditCupRoute.NEW`) with validation |
| `DrinkTypesRoute`, `CustomDrinkRoute(drinkTypeId)` | Searchable catalogue, Reorder tab, add (`CustomDrinkRoute.NEW`) or edit/delete a custom drink (edit button on its row) |
| `ThemeRoute`, `HomeScreenRoute`, `UnitsRoute`, `WeekStartRoute` | Appearance and general preferences |
| `AdvancedRoute`, `AboutRoute`, `UpdateRoute` | Re-arm alarms + design gallery (debug); version, licences, legal/help links (privacy, terms, support — open on the website); App updates: automatic and manual checks, download with progress + SHA-256 verification, system-installer hand-off |

Day reset time (time picker), Reset data (two confirmations, last row of Data) and the Data rows act inline on the home.

## Behaviour notes
- Every reminder change persists through `ReminderRepository` and then calls `ReminderScheduler.rescheduleAll()`
  (`RemindersViewModel`, serialised by a mutex). Profile, units and day-reset edits go through
  `UpdateProfileUseCase`, which reschedules too.
- Data uses the Storage Access Framework (`CreateDocument` / `OpenDocument`, no storage permission).
  "Share history as CSV" writes `cache/settings_exports/` and shares it through this module's own
  `SettingsFileProvider` (authority `${applicationId}.settings.files`).
- Deleting a custom drink archives it (`drink_type.isArchived`, hidden everywhere a drink is picked) when a log or
  cup points at it, otherwise deletes it; the last active drink cannot be deleted. Editing a drink does not change
  cups already made from it (cups keep their own factor, name and icon).
- Restore writes the database in one transaction (`TransactionRunner`), then profile and settings; every failure
  is a snackbar (`DataMessage.RestoreFailed`, `Failed`, `FileFailed`), never a crash.
- Privacy, terms and support are pages on `wateri.vercel.app` opened in the browser (`AboutLinks`, Arabic on
  `/ar/…`); the app sends nothing with the link, like the scientific sources.
- App updates (`update/`) are the only networked part of the app and check at launch by default. Downloads require a tap:
  `HttpUpdateService` reads `https://wateri.vercel.app/update.json` and downloads `…/download/wateri-<version>.apk`,
  verifies its SHA-256, then `ApkInstaller` opens the system installer. `INTERNET` and `REQUEST_INSTALL_PACKAGES`
  live in this module's manifest. See `docs/UPDATES.md`.
- Resources are prefixed `settings_` (strings, plurals, drawables `settings_ic_*`, xml).

## Tests
`./gradlew :feature:settings:check` — JVM tests with fakes: reminder editor (type switch, slots,
snooze, week days, previews, messages), message placeholder insertion, cup form + editor validation,
data actions (export/import round trip, backup/restore, invalid backup, file failures), profile goal
rules, unit conversion previews, search, drink grouping, the update flow (version compare, manifest
parsing, SHA-256 verify, download → verify → install state machine) and the localized About links.

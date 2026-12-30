# :core:domain (pure Kotlin/JVM)

Use cases and pure engines. No Android imports; time comes from an injected `java.time.Clock`.

Package ownership:

| Package | Content | Owner |
|---|---|---|
| `repository` | Repository interfaces implemented by `:core:data` (signatures are a shared contract) | Fable |
| `reminder` | `ReminderScheduler`, `QuickLogHandler` (contracts); `ReminderPlanner`, `ReminderGate`, `ReminderMessageFormatter` | S2 |
| `goal`, `hydration`, `time`, `drink`, `achievement`, `backup`, `usecase` | `GoalCalculator`, `HydrationMath`, `DayWindow`, `DrinkCatalog`, `AchievementEvaluator`, codecs, use cases | S1 |

Every engine has unit tests (JUnit4 + Truth).

## Public API (S1)
- `goal.GoalCalculator(profile)` → `Milliliters`; `profile.ProfileDefaults.PROFILE`.
- `hydration.HydrationMath` (hydrated / percent / remaining / total), `hydration.DailyProgress`.
- `time.DayWindow` (app-day windows from `dayStartAt`), `time.CurrentDay.flow(clock, dayStartAt)`.
- `drink.DrinkCatalog` (59 seeded types, stable ids), `drink.DefaultCups`.
- `achievement.AchievementEvaluator` (`newlyUnlocked`, `progress`), `AchievementInput`, `AchievementRules` (`BARREL_ML`…).
- `backup.BackupSnapshot`, `BackupCodec` (impl in data), `CsvExporter`, `CsvImporter`.
- `usecase.*`: `LogDrinkUseCase` (+ `LogDrinkRequest`), `QuickLogCupUseCase` (= `QuickLogHandler`), `UndoLastDrinkUseCase`,
  `UpdateProfileUseCase`, `ObserveTodayProgressUseCase`, `ObserveHistoryUseCase` (+ `HistoryRange`, `HistorySummary`),
  `CompleteOnboardingUseCase` (+ `OnboardingAnswers`), `RecordFirstUseUseCase`, `EvaluateAchievementsUseCase`, `MarkProgressSharedUseCase`,
  `ResetDataUseCase`, `ExportCsvUseCase`, `ImportCsvUseCase`, `BackupUseCase`, `RestoreUseCase`.

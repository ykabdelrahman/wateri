# :core:model (pure Kotlin/JVM)

Immutable domain entities and value objects shared by every layer. No Android, no persistence or
serialization annotations, no business rules (formulas live in `:core:domain`).

| Package | Types |
|---|---|
| `unit` | `Milliliters` (value class + conversions), `VolumeUnit`, `WeightUnit` |
| `drink` | `DrinkLog`, `DrinkLogSource`, `Cup`, `DrinkType`, `HydrationFactor` |
| `profile` | `Profile`, `Gender`, `ActivityLevel`, `Climate` |
| `reminder` | `Reminder`, `ReminderType`, `ReminderSettings`, `ReminderMessage`, `ReminderPlaceholders`, `WaterLevelCheckpoint`, `ReminderDefaults` |
| `achievement` | `AchievementId`, `AchievementCategory`, `Achievement` |
| `appearance` | `Character`, `CharacterId`, `CharacterCategory`, `ThemeId`, `HomeLayout`, `DarkMode`, `AppSettings` |

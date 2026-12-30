# Testing

## Automated

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
./gradlew check :app:assembleDebug :app:assembleRelease
```

`check` runs every module's JVM unit tests (JUnit4 + Truth + Turbine; fakes, MockK only at boundaries), ktlint and
Android lint. Modules that need the Android runtime opt into Robolectric with the `wateri.android.robolectric`
plugin (Robolectric, `androidx.test` core/ext-junit, `isIncludeAndroidResources`, 1 GB test heap); each pins the
emulated SDK to 34 in `src/test/resources/robolectric.properties`, because Robolectric does not emulate our
targetSdk 37 yet. The first run downloads Robolectric's SDK 34 jar (~200 MB) into `~/.m2`. The pure engines (`GoalCalculator`, `HydrationMath`, `ReminderPlanner`, `ReminderGate`,
`AchievementEvaluator`, CSV / JSON codecs) carry most of the tests; view models are tested with fake
repositories. One module at a time: `./gradlew :feature:settings:check`.

On this 4-core machine a full run takes about 10 minutes; `:app:assembleRelease` (R8) adds a few more.

### Android runtime without a device (Robolectric)

| Module | Tests | What they prove |
|---|---|---|
| `:core:data` | `db/DatabaseMigrationRoomTest` | `MigrationTestHelper` creates a v1 file with logs, a reminder and an achievement, migrates to v2, validates it against `core/data/schemas/…/2.json`, then a real `WateriDatabase` reads the rows (`goalAtLogMl` null); a v2 file with a custom drink migrates to v3 (`drink_type.isArchived` = 0) and validates against `3.json`. `db/DatabaseMigration34Test`: v3 → v4 archives and deactivates the retired alcoholic types, archives cups on them, caps drink-type and cup factors above 1.0, adds a Water cup when no active cup is left, leaves logs untouched, and validates against `4.json`. `db/DatabaseMigration45Test`: v4 → v5 archives and deactivates the trace-alcohol types (Kombucha, Kefir, Kvass), archives cups on them, adds a Water cup when no active cup is left, leaves logs and ordinary drinks (Ayran) untouched, and validates against `5.json`; `DatabaseMigrationsTest` pins the frozen v4 id list. The schemas are test assets (`core/data/build.gradle.kts`). |
| `:core:data` | `db/dao/DrinkLogDaoTest`, `CupDaoTest`, `DrinkTypeDaoTest`, `ReminderAndAchievementDaoTest` | In-memory Room: inserts, inclusive day windows, archived rows hidden, hydration totals (0 for an empty day), last log, update, archive, delete all; cup upsert/order/reorder/archive; a custom drink is deleted, or archived (inactive, kept) when a log or cup points at it, and seeded drinks are never removed; reminder order/upsert/delete; achievement upsert by id. |
| `:core:data` | `repository/RoomTransactionRunnerTest` | Writes inside `RoomTransactionRunner.run` are rolled back when the block throws (what keeps a failed restore from touching the old data). |
| `:core:notifications` | `receiver/ReminderAlarmReceiverTest` | A real `REMINDER` broadcast → `ReminderFireHandler` gate → `AndroidNotificationPoster` → shadow `NotificationManager` (title, text, cup buttons), re-arm; a late alarm posts nothing but still re-arms, while one marked `armedInexact` gets 120 minutes; tapping the posted cup button's `PendingIntent` logs that cup and dismisses the reminder. |
| `:core:notifications` | `notification/AchievementNotificationsTest` | One or several unlocks post one notification on the `achievements` channel ("Achievement unlocked" / "2 achievements unlocked" with the titles listed); nothing without unlocks or without the notification permission. Which logs notify (reminder button and widget, only with the setting on; never a shortcut) is `QuickLogCupUseCaseTest` in `:core:domain`. |
| `:core:notifications` | `receiver/QuickLogReceiverTest`, `RescheduleReceiversTest` | Quick log adds a row (source NOTIFICATION), cancels the notification and sends the package-local `DRINK_LOGGED`; boot, package replaced, exact-alarm permission, time set / time zone / date change and the day-reset `PendingIntent` each call `rescheduleAll()` once; wrong actions are ignored. |
| `:feature:home`, `:feature:log`, `:feature:settings` | `HomeSemanticsTest`, `LogSemanticsTest`, `SettingsSemanticsTest` | Compose UI on Robolectric (`createComposeRule`): what TalkBack reads (labels, headings, progress range, live region, switch role) and that each control has a click action. See [ACCESSIBILITY.md](ACCESSIBILITY.md). The Other drinks amount shows and speaks "Counts as 225 ml" for a drink whose factor is not 1 (`LogViewModelTest` covers the edit case, where the log keeps its own stored factor). |
| `:feature:home` | `ReminderBannerCardTest` | The "Reminders may arrive late" banner (native graphics, real font metrics): "Allow alarms" and "Battery settings" keep a 12 dp gap side by side (wide card) or stacked (320 dp phone card), stay 48 dp tall, inside the card and not cut off at font scale 1, 1.3 and 2, in English and in Arabic right to left. |
| `:feature:settings` | `SettingsDataAboutContentTest` | Reset data is the last Data row and there is no share-the-app row; an existing custom drink has Delete drink (with its confirmation) and no caffeine row, a new one has no delete; a custom drink's edit button opens it; the factor example reads "8 oz counts as 7.2 oz" for ounces; the privacy policy shows every section as a heading. |
| `:core:designsystem` | `haptics/WateriHapticsTest`, `achievement/AchievementCopyTest` | The haptics gate follows the setting (also for the overridden `LocalHapticFeedback`) and survives a dialog window; notification titles equal the in-app achievement titles. |
| `:feature:settings` | `SettingsCleanupContentTest` | Rows appear only when they do something: "Skip for" only while skipping is on, "Summary time" only while the summary is on, Water fill tilt disabled outside the Character layout, no sound / permission rows on the Reminders screen; the goal sheet's Done is disabled outside 0.5–10 L. |
| `:app`, `:core:common` | `LocalizationParityTest`, `locale/AppLocalesTest` (plain JVM) | Every translatable key of every module's `values/` exists in each `values-*` translation with the same placeholders, defaults use positional placeholders; Arabic is formatted with Latin digits. See [LOCALIZATION.md](LOCALIZATION.md). |
| `:core:designsystem` | `health/HealthExplainersTest` | The goal explainer lists the user's own lines (weight, activity, pregnancy, climate, rounding, total) and the disclaimer, Set my own goal calls back, the sex line is for men only; a source opens with `ACTION_VIEW`; the drink explainer example follows the unit and cites the Beverage Hydration Index study as plain text (no unchecked DOI link in the sources); "counts as" appears only when the factor changed the amount. |
| `:feature:settings`, `:feature:onboarding`, `:feature:home`, `:feature:history` | `SettingsHealthContentTest`, `GoalExplainerStepTest`, `HomeCountsAsTest`, `HistoryCountsAsTest` | The goal explainer opens from Profile and the onboarding goal step, Other drinks and About show the drink explainer and the sources (no Alcohol group); Home cups, today's drinks and History rows read "250 ml · counts as 225 ml" (and say so to TalkBack) only when the factor is not 1. |
| `:feature:log`, `:feature:onboarding`, `:feature:home` | `AmountDisplayLayoutTest`, `PermissionStepTest`, `HomeProgressMapperTest` | Regressions found on the phone in W6: the Other drinks amount block is as tall without a counts-as line as with one (the drink chips do not jump); Allow after a grant made while the permission step is showing says reminders are on; the loading Home state does not register the accelerometer. |
| `:core:designsystem` | `ContrastTest` (plain JVM) | WCAG AA ratios of the colour tokens in every theme, light and dark. |
| `:core:designsystem` | `visual/CharacterArtTest`, `visual/ArtworkBitmapTest` | Saved IDs still resolve. Android renders 24 distinct companions at three water levels with no leakage, moving details and a repeatable still pose. All six settings render by day and at night. The 29 drink illustrations remain distinct with one tint. |
| `:core:designsystem` | `TabLayoutTest`, `WateriTimePickerTest` | Phone controls stack above the page, landscape controls follow the reading direction, and the time editor keeps Done beside the keyboard fields. Closing after switching input modes leaves the time unchanged. |
| `:feature:home`, `:feature:log` | `HomeSemanticsTest`, `LogSemanticsTest` | Wide screens put quick cups beside the companion. Tablets show editable entries below the cups and open the catalogue at the selected drink, with the time and keypad alongside it. |
| `:feature:widgets` | `WidgetPreviewTest` | Android inflates all four fallback picker layouts under the launcher’s `RemoteViews` restrictions. |
| `:feature:widgets` | `ProgressWidgetsTest` | Glance renders the ring, companion and progress bar with totals and accessible descriptions. |
| `:feature:widgets` | `cup/CupWidgetContentTest` | Glance `runGlanceAppWidgetUnitTest` on the cup (home) widget: total, percent, remaining or "Goal reached", one `LogCupAction` button per cup with its cup id (4 wide, 2 small), the no-cups hint. |

The receivers are `@AndroidEntryPoint`. Instead of Hilt test plumbing, `receiver/ReceiverTestApp` (set with
`@Config(application = …)`) implements Hilt's `GeneratedComponentManager`: the generated receiver base class asks it
for the component and it hands each receiver to the test, which sets the `@Inject` fields to fakes.

Not covered off-device: real alarm delivery and Doze / OEM freezing (see [REMINDERS_TESTING.md](REMINDERS_TESTING.md)),
notification sound and sticker placement by the system, widgets placed on a real launcher and their `WidgetRefreshWorker`, the
Compose screens on a real display.

### On-device suite (`app/src/androidTest`)

| Test | What it proves |
|---|---|
| `OnboardingSmokeTest` | Fresh install → welcome, the three tour pages with Lulu selected, name, Male, weight, Sedentary, climate, calculating, goal (the number `GoalCalculator` gives), "Not now", "Start hydrating" → Today shows that goal with Lulu. |
| `DatabaseMigrationDeviceTest` | The v1 → v2 migration on the device's own SQLite (schemas added as `androidTest` assets in `app/build.gradle.kts`); the v2 → v3, v3 → v4 and v4 → v5 steps are covered on Robolectric only. |

Use a **disposable test device or emulator**. The connected Gradle suite uses the test orchestrator
with `clearPackageData`. Both app variants share the package name `com.wateri.alarm`. Clearing it
removes the profile, history, settings and custom drinks. The test runner expects a clean English
install. The following commands address one named test emulator even when a phone is connected.

```bash
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest
export TEST_SERIAL=emulator-5554  # Replace with your disposable emulator's serial
adb -s "$TEST_SERIAL" install -r app/build/outputs/apk/debug/app-debug.apk
adb -s "$TEST_SERIAL" install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s "$TEST_SERIAL" shell pm clear com.wateri.alarm
adb -s "$TEST_SERIAL" shell am instrument -w com.wateri.alarm.test/androidx.test.runner.AndroidJUnitRunner
```

When every attached device is disposable, `./gradlew :app:connectedDebugAndroidTest` also generates
an HTML report in `app/build/reports/androidTests/connected/debug/index.html`.

## On a device

Install the matching release build and check the crash log on the test device.

```bash
adb -s "$TEST_SERIAL" install -r app/build/outputs/apk/release/app-release.apk
adb -s "$TEST_SERIAL" logcat -b crash
```

The [screenshots](../README.md) use a fictional profile on an API 37 emulator at 864×1872 pixels,
with English and Arabic layouts. For a tablet-sized display, set the test emulator to 1536×2048 at
250 dpi and rotate it. Restore the emulator’s original size and density after testing. Keep contacts,
the share sheet and any personal data out of screenshots.

| Area | Check |
|---|---|
| Launch | Cold start in light and dark mode. Check the W in the launcher and system launch screen. A fresh install should open on an interactive Welcome page. After setup, reopen to Today without a placeholder companion. |
| Onboarding | Try the full tour and Skip tour. Choose a companion, complete the profile, compare the goal with `GoalCalculator`, and verify the same companion appears on Today. |
| Home | Tap a cup, check the water level and Undo, then try Log a drink. Tap the companion to change it. Check the ring and grid layouts, shake to undo and the goal celebration. |
| Log | Search, replace the suggested amount, change the date and enter a time with the dial or keyboard. Edit and delete a history entry. Check the totals. |
| Tablet | Tap an entry below Quick add on Today. Verify that its drink is selected in the catalogue, change only the amount, then save. Check that Today and History show the same updated total and the original time. Repeat with a larger system font and check that the keypad can scroll while the amount and Save changes stay visible. |
| History | Check Day, Week, Month and Year, period changes, breakdown, search, filtering, clear filter and All logs. |
| Badges | Log a first drink. Check the badge, unlock date and share sheet. Compare the collection with the Earned tab. |
| Settings | Preview all three water levels. Try tap and drag reordering in My cups and Other drinks. Check themes, display modes, units, week start, day reset and About. |
| Data | Export CSV and Share history as CSV, import CSV, Back up then Reset data (last row of Data) then Restore: the logs come back. |
| Widgets | Add all four from the launcher; a cup button logs (source WIDGET) and the app and widgets agree within a few seconds. |
| Reminders | See below. |

## Reminders

Details, expected `dumpsys` output and the gate table: [REMINDERS_TESTING.md](REMINDERS_TESTING.md).

- **Debug build:** the receivers are exported (`core/notifications/src/debug/AndroidManifest.xml`), so
  `am broadcast` can fire a reminder, a quick-log, the summary and the day reset directly.
- **Release build:** they are not exported. Check that alarms are armed with
  `adb shell dumpsys alarm | grep -A3 com.wateri` (one `com.wateri.action.REMINDER` per slot, plus
  `DAY_RESET` and `SUMMARY`), then add a custom reminder two minutes ahead in Settings › Reminders and wait for
  the notification; tap a cup button and confirm the drink appears in today's log.

## Release build

- `isMinifyEnabled` and `isShrinkResources` are on; the rules R8 needs beyond the libraries' own consumer rules
  are in `app/proguard-rules.pro`, each with its reason. A crash that only happens in release usually means a
  class reached by reflection or by name was renamed or removed: decode the stack trace with
  `app/build/outputs/mapping/release/mapping.txt` (`retrace` in the SDK's cmdline-tools) before adding a rule.
- Signing: `tools/release/make-keystore.sh` creates `wateri-release.jks` and `keystore.properties` (both
  gitignored). Without them the release APK is signed with the debug key: fine for testing, not for
  distribution.
- Run `./gradlew :app:lintDebug :app:lintRelease`. Open
  `app/build/reports/lint-results-release.html` for the current report. The version checks for
  Gradle and its dependencies vary with the available updates. Review those separately from UI
  issues. The `ReportShortcutUsage` hint concerns launcher ranking of dynamic shortcuts.
- Play bundle: `./gradlew :app:bundleRelease`, then the bundletool check in [RELEASE.md](RELEASE.md).

# :core:notifications

Reminders on Android: channels, the reminder notification (optional companion sticker, message, up to three quick-log cup
actions), the exact-alarm scheduler and the receivers. Implements `ReminderScheduler` from `:core:domain`;
the pure planning and gate logic (`ReminderPlanner`, `ReminderGate`) lives in the domain. See analysis §1.

| Package | Content |
|---|---|
| `alarm` | `AlarmReminderScheduler` (`rescheduleAll()`), `AlarmPlan`, `AlarmGateway` / `AndroidAlarmGateway` (`setExactAndAllowWhileIdle`, `setAndAllowWhileIdle` without exact-alarm access), `ReminderIntents`, `PrefsScheduledIdStore` (armed ids) |
| `receiver` | `ReminderAlarmReceiver`, `QuickLogReceiver`, `SummaryReceiver`, `RescheduleReceivers.kt` (`DayResetReceiver`, `BootReceiver`, `TimeChangeReceiver`) |
| `notification` | `NotificationChannels` (per-sound reminder channel `reminders_<sound>`), `ReminderFireHandler`, `AndroidNotificationPoster`, `ReminderContent`, `QuickLogLabels`, `SoundUris` |
| `permission` | `NotificationPermission`, `ExactAlarmPermission` helpers used by onboarding and settings |

Manifest permissions are declared in `:app`. The receivers are exported only in debug builds
(`src/debug/AndroidManifest.xml`) so `am broadcast` can reach them; see `docs/REMINDERS_TESTING.md`.

## Reminder artwork

`ReminderFireHandler` passes the saved companion ID to the notification only when stickers are enabled.
The app supplies a `ReminderSticker` binding, which draws the same transparent portrait as the Settings
preview. The sticker contains no water level. The notification module remains independent of Compose.

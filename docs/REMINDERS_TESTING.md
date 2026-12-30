# Reminders: manual verification

The pure parts (`ReminderPlanner`, `ReminderGate`, `ReminderMessageFormatter`, `RequiredPercent`,
`SummaryPlanner`) and the scheduler and fire logic are covered by unit tests:

```
./gradlew :core:domain:test :core:notifications:test
```

This page is for checking the Android side on a device or emulator with a **debug** build. Debug builds
export the internal receivers (`core/notifications/src/debug/AndroidManifest.xml`), so `am broadcast` can
reach them. Release builds don't export them.

The application ID is `com.wateri.alarm`. Receivers live in `com.wateri.core.notifications.receiver`.

## 0. Setup

Use a disposable emulator. These tests change permissions, add drinks and can reboot the device.
Set `TEST_SERIAL` to the same emulator used in [Testing](TESTING.md#on-device-suite-appsrcandroidtest).

```bash
export TEST_SERIAL=emulator-5554  # Replace with your disposable emulator's serial
adb -s "$TEST_SERIAL" install -r app/build/outputs/apk/debug/app-debug.apk
adb -s "$TEST_SERIAL" shell pm grant com.wateri.alarm android.permission.POST_NOTIFICATIONS
adb -s "$TEST_SERIAL" shell appops set com.wateri.alarm SCHEDULE_EXACT_ALARM allow
adb -s "$TEST_SERIAL" logcat -s Wateri
```

Every reminder decision goes to the diagnostics log ([DIAGNOSTICS.md](DIAGNOSTICS.md)): one line per
reschedule (mode and next fire times), per delivered alarm (lateness and the gate's `Reason`, e.g. `FIRE` or
`SNOOZED_AFTER_LOG`) and per quick-log. Debug builds mirror it to Logcat as `[Reminders] …` under tag `Wateri`;
release builds keep it in the file only (Settings › Advanced › Share diagnostics).

Open the app once and finish onboarding. Rescheduling happens on every log, on settings or profile changes, and
on the broadcasts below.

## 1. Alarms are armed

```bash
adb -s "$TEST_SERIAL" shell dumpsys alarm | grep -A3 com.wateri.alarm
```

Expected:
- One `RTC_WAKEUP` entry with `act=com.wateri.action.REMINDER` per slot. Each slot shows its *next* occurrence:
  slots that already passed today show tomorrow's time.
- With exact access: `window=0 exactAllowReason=permission`. With `appops set … deny`, the alarms are inexact.
- One `com.wateri.action.DAY_RESET` at the next `Profile.dayStartAt` (default 00:00), request code 920115.
- One `com.wateri.action.SUMMARY` at the summary time when the summary is on: Settings › Reminders › Reminder
  options › Summary time, or the reminder window's end (default 19:00) while no time was ever picked
  (`ReminderSettings.summaryTime` is null, `summaryAt` falls back to `end`).

To list the armed ids alone:

```bash
adb -s "$TEST_SERIAL" shell run-as com.wateri.alarm cat shared_prefs/wateri_reminder_alarms.xml
```

## 2. Fire a reminder now

`scheduledAt` is epoch millis. Use the current time so the gate's lateness check passes (60 minutes for exact
alarms; 120 minutes when the intent carries `--ez armedInexact true`, which the scheduler sets on alarms armed
without the exact-alarm grant, because Android may hold those back for about an hour):

```bash
adb -s "$TEST_SERIAL" shell am broadcast -a com.wateri.action.REMINDER -n com.wateri.alarm/com.wateri.core.notifications.receiver.ReminderAlarmReceiver --ei plannedId 1 --el scheduledAt $(($(date +%s)*1000))
```

Check for a "Time to hydrate" notification with one of the active messages (placeholders filled in)
and up to three cup buttons. With stickers enabled, the image should match the companion on Today.
Change companions, fire another reminder and check that the new one appears. Turn stickers off and
verify that the next reminder has no companion image.

The buttons show the volume alone ("250 ml") when the three volumes differ,
otherwise the volume plus the first word of the cup name, at most 12 characters. Logcat shows `reminder 1 at …: FIRE`.

`#requiredpercent` is the elapsed share of the day's reminder span: the start/end window for Interval reminders,
and for fixed-time (Static) reminders the span from the first to the last enabled slot (slots after midnight count
as the end of the app day). With fewer than two enabled slots it falls back to the start/end window. Water-level
reminders use their checkpoint's percent.

Gate checks (logcat shows the `Reason` for each):

| Setup | Expected reason |
|---|---|
| `scheduledAt` 61 min ago: `$((($(date +%s)-3660)*1000))` | `TOO_LATE` |
| The same plus `--ez armedInexact true` | `FIRE` (up to 119 min late) |
| Reminders master toggle off | `DISABLED` |
| Today's weekday unticked | `WEEKDAY_EXCLUDED` |
| "Stop at 100 %" on and goal reached | `GOAL_REACHED` |
| Snooze after log on (30 min) and a drink logged just now | `SNOOZED_AFTER_LOG` |
| Water-level type, `--ei checkpointPercent 15` after logging more than 15 % | `CHECKPOINT_REACHED` |

## 3. Quick-log from the notification

Tap a cup button. Expected: the notification closes, the in-app pour sound plays (if Settings › Sounds is on; it is a UI sound, not the reminder tone), and the drink
appears in today's log with source NOTIFICATION. Alarms are re-armed: check `dumpsys alarm` again, and with
snooze on the next reminder is suppressed for 30 min.

Or send it directly (cup ids come from the `cup` table):

```bash
adb -s "$TEST_SERIAL" shell am broadcast -a com.wateri.action.QUICK_LOG -n com.wateri.alarm/com.wateri.core.notifications.receiver.QuickLogReceiver --el cupId 1 --ei notificationId 7001
```

## 4. Summary

```bash
adb -s "$TEST_SERIAL" shell am broadcast -a com.wateri.action.SUMMARY -n com.wateri.alarm/com.wateri.core.notifications.receiver.SummaryReceiver
```

Expected: "Your day in water: You reached X% today (Y of Z)", on the "Daily summary" channel.

## 5. Day reset, boot, time change

```bash
adb -s "$TEST_SERIAL" shell am broadcast -a com.wateri.action.DAY_RESET -n com.wateri.alarm/com.wateri.core.notifications.receiver.DayResetReceiver
```

```bash
adb -s "$TEST_SERIAL" reboot
```

After the reboot, `dumpsys alarm | grep com.wateri` lists the same alarms again (from `BootReceiver`).

Time-zone change (on an emulator, or a device with automatic time zone off):

```bash
adb -s "$TEST_SERIAL" shell cmd alarm set-timezone America/New_York
```

Expected: the alarms move so that they still fire at the same *local* times. `TIME_SET` and `DATE_CHANGED`
behave the same way. `DATE_CHANGED` is not on Android's implicit-broadcast exemption list, so it may never
arrive at a manifest receiver. The DAY_RESET alarm covers that case.

Exact-alarm permission: revoke and grant it again in Settings › Apps › Wateri › Alarms & reminders. Android
broadcasts `SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED` when it is granted, and `dumpsys alarm` then
shows `exactAllowReason=permission` again. Wateri listens for it twice: the manifest `BootReceiver`, plus a
runtime receiver registered by `ReminderHealthInitializer` for as long as the process lives. If neither runs, the
next time the app comes to the foreground `ReminderHealthMonitor` compares `canScheduleExactAlarms()` with the
value saved at the last reschedule (`exact_allowed` in `wateri_reminder_alarms.xml`) and re-arms if it changed.

To check this without the broadcast: grant access with the app in the background, then bring the app to the
front. `dumpsys alarm` should switch from `window=+1h…` to `window=0 exactAllowReason=permission`.

## 6. Reminder sound and vibration

Settings › Notification sounds lists eight bundled tones (Droplet, the default, Two drops, Bubbles, Stream, Glass
bell, Chime, Marimba, Ping), Phone default and Silent, plus a Vibrate switch. The tones are
`core/notifications/src/main/res/raw/notif_*.ogg`, generated by `tools/notifications/gen_notification_sounds.sh`
(kept in release builds by `res/raw/keep.xml`). `ReminderSettings.sound` is stored as its key (`droplet`, `system`,
`silent`…); null (installs from before the catalogue) and unknown values read as Droplet, the old picker's
`sound_*` ids as the nearest tone.

Android fixes a channel's sound and vibration once it exists, so each choice has its own channel:
`reminder_v2_<key>_<vib|novib>`. `NotificationChannels.ensureReminder` (every reschedule and every reminder) creates
it and deletes the legacy `reminders` / `reminders_*` channels and any other `reminder_v2_*` one;
`ensureStatic` (achievements and the daily summary) never deletes anything, so the summary cannot dismiss a
reminder. A deleted channel id comes back with the user's old system settings if it is created again, so a reset
must bump the prefix (`reminder_v3_`), never reuse an id.

```bash
adb -s "$TEST_SERIAL" shell dumpsys notification | grep -A3 "mId='reminder_v2"
# expect exactly one, e.g. mId='reminder_v2_droplet_vib' … mSound=android.resource://com.wateri.alarm/raw/notif_droplet
# Silent: mSound=null with mVibrationEnabled=true (vib) or false (novib); Phone default: content://settings/system/notification_sound
adb -s "$TEST_SERIAL" shell dumpsys notification | grep "mId='reminders"   # expect nothing after the first reschedule on this version
```

On the phone, for each tone: tap it on the sounds screen (the preview plays through the notification stream, like
the reminder) and fire a reminder (section 1) in each ringer mode:

| Ringer | Expected |
|---|---|
| Normal, notification volume > 0 | The chosen tone plays, heads-up shows, vibrates if Vibrate is on |
| Vibrate | No sound; vibrates if Vibrate is on; the sounds screen shows the "silent, vibrate or Do Not Disturb" note |
| Silent / Do Not Disturb | No sound (DND may also hide the heads-up); the note shows |

Switching tones replaces the channel (only one `reminder_v2_*` in `dumpsys`). The daily summary stays on the
`summary` channel with the phone's default sound, and posting it leaves the reminder channel alone.

## 7. Known OEM limitations

On some Infinix, Tecno and itel phones, XOS can delay reminders while an app is in the
background. Wateri uses the application ID `com.wateri.alarm` to improve delivery on these
devices. To test reminder delivery, schedule a reminder a few minutes ahead, return to the launcher,
turn the screen off and check whether it arrives at the expected time.

If reminders arrive late, check notification permissions, exact-alarm access and battery
optimization using the controls in the app. Record the device model and Android version when
reporting a delay.

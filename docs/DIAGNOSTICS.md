# Diagnostics

Wateri has no analytics or crash SDK. Field problems are diagnosed from two sources:

1. **Play Console › Android Vitals** for crashes and ANRs. Android reports these itself; the R8 mapping must be
   uploaded with each release to read the stack traces (see [RELEASE.md](RELEASE.md)).
2. **The diagnostics log** described here: a local text file the user can share on purpose, mainly for reminder
   problems that Vitals cannot see (late, missing or skipped reminders on aggressive OEM ROMs).

## Where it lives

- `filesDir/diagnostics/wateri.log` (current) and `wateri.log.1` (previous). When the current file would pass
  128 KB it becomes `wateri.log.1`, replacing the older one, so the log never takes more than ~256 KB.
- `filesDir/diagnostics/last_crash`: epoch millis of the last recorded crash, shown in Settings.
- Code: `core/common/.../diagnostics/` (`DiagnosticsLog`, `FileDiagnosticsLog`, `RotatingLogFile`,
  `DiagnosticsCrashHandler`, `DeviceInfo`). Writes are queued on one background thread (`wateri-diagnostics`),
  so logging never blocks the main thread. A crash is written synchronously (up to 1.5 s) before the process dies.
- Debug builds also mirror every line to Logcat: `adb logcat -s Wateri` (lines look like `[Reminders] …`).
- The directory is app-private. With `allowBackup="true"` and no backup rules, Android's own device backup may
  include it like any other app file.

## What is logged

| Tag | Event | Example |
|---|---|---|
| `Startup` | Process start; failures of the startup work | `process start` |
| `Reminders` | Every reschedule: alarm mode, why (exact grant, OEM match, user setting), each slot's next fire time, day reset and summary times | `scheduled 3 reminders mode=ALARM_CLOCK (exactAllowed=true alarmClockOem=true setting=AUTO) next=[2@2026-10-24T12:00+03:00, …] dayReset=… summary=…` |
| `Reminders` | Cancel all | `cancelled all alarms` |
| `Reminders` | Alarm delivered: slot id, planned time, lateness, gate decision | `alarm received: reminder 2 planned 2026-10-24T12:00+03:00 late 41s gate=SNOOZED_AFTER_LOG inexact=false` |
| `Reminders` | Summary alarm delivered | `summary alarm received for 2026-10-24` |
| `Reminders` | Boot, package replaced, exact-alarm grant broadcast, time / zone / date change, day reset | `android.intent.action.BOOT_COMPLETED: rescheduling` |
| `Reminders` | Exact-alarm grant changed since the last reschedule (checked on every foreground) | `exact-alarm grant changed: was=false now=true; rescheduling` |
| `Reminders` | Health changes: exact alarms, battery-optimisation exemption, notifications | `health: exactAlarms=true batteryOptimisationIgnored=false notifications=true` |
| `Reminders` | `setAlarmClock` or exact alarm refused, fallback used; receiver timeouts and failures (with stack trace) | `exact alarm refused, armed inexact instead` |
| `Reminders` | Quick-log button pressed (cup id only) | `quick log cup 3 from notification 1001` |
| `Crash` | Uncaught exception: thread, app version, device, OEM, Android version, full stack trace | `uncaught exception on thread main; Wateri 1.0.0 (1); Xiaomi 2201117TG (brand Redmi); Android 14 (API 34)` |

**Never logged:** drink amounts, totals, goals, percentages, profile fields (name, weight, gender…), cup names or
volumes, reminder message or notification text. Callers log ids, times, enum reasons and on/off states only.
`ReminderFireHandlerTest` (`diagnostics keep the gate reason and lateness but never amounts…`) fails if an amount,
the goal, the name or the notification text reaches the log. When adding a log line, keep to that rule and log
from code with a JVM test where possible.

The crash handler (`DiagnosticsCrashHandler`, installed in `WateriApplication.onCreate` right after Hilt
injection) always delegates to the previous default handler, so Android still shows the crash dialog and reports
it to Android Vitals. Crashes before `Application.onCreate` (e.g. in a ContentProvider) are only in Vitals.

## How a user shares it

Settings › Advanced › **Diagnostics** shows the log size and the last crash time, with:

- **Share diagnostics**: writes a header plus the log to the settings share cache
  (`cache/settings_exports/wateri-diagnostics-YYYY-MM-DD.txt`) and opens the system share sheet with it as
  `text/plain` via `SettingsFileProvider`. The user picks the target (email, chat, Files…).
- **Clear**: deletes both log files and the crash marker.

The footer says the log is only sent when the user shares it. Ask a user for it with something like: "Open
Wateri › Settings › Advanced › Share diagnostics and send the file to us."

## Reading a shared file

```
Wateri diagnostics, exported 2026-10-24T18:02:11+03:00
Wateri 1.0.0 (1); Xiaomi 2201117TG (brand Redmi); Android 14 (API 34)
Last crash: none
----
2026-10-24T09:00:03.118+03:00 I/Startup: process start
2026-10-24T09:00:03.402+03:00 I/Reminders: health: exactAlarms=true batteryOptimisationIgnored=false notifications=true
2026-10-24T09:00:03.455+03:00 I/Reminders: scheduled 3 reminders mode=ALARM_CLOCK (…) next=[…]
2026-10-24T12:00:41.007+03:00 I/Reminders: alarm received: reminder 2 planned 2026-10-24T12:00+03:00 late 41s gate=FIRE
```

- Lines are oldest first, in the phone's local time with its UTC offset. Level letter: `I`nfo, `W`arn, `E`rror.
  Stack traces follow their line.
- **Missing reminder**: find the `scheduled` line that listed the slot, then look for its `alarm received` line.
  None means the alarm was never delivered (OEM killed or froze the app: check `mode`, `alarmClockOem` and the
  `health` battery line). Present with a `gate=` other than `FIRE` means the app skipped it on purpose
  (`TOO_LATE`, `DISABLED`, `WEEKDAY_EXCLUDED`, `GOAL_REACHED`, `SNOOZED_AFTER_LOG`, `CHECKPOINT_REACHED`).
- **Late reminder**: `late Ns` is delivery minus planned time. Minutes late with `mode=INEXACT` means the
  exact-alarm grant was missing; with `EXACT` on a known OEM, suggest Automatic / Always in "Treat reminders as
  alarms" (Settings › Reminders › Reminder options). `inexact=true` means the alarm was armed without the
  exact-alarm grant; such reminders are dropped as `TOO_LATE` only from 120 minutes late (60 otherwise).
- **Gaps** between `process start` lines and nothing else usually mean the process was killed and not restarted
  by the alarm.
- **Crashes**: the stack trace is obfuscated in release builds. Retrace it with the release's archived
  `mapping.txt` (`retrace mapping.txt crash.txt` from the Android SDK's cmdline-tools), see [RELEASE.md](RELEASE.md).

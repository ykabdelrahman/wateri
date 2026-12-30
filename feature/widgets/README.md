# :feature:widgets

Glance home-screen widgets. All read one `WidgetState` (`state/`), mapped purely from
`ObserveTodayProgressUseCase` + `SettingsRepository` + `ProfileRepository` + `CupRepository`.

| Widget | Size | What |
|---|---|---|
| `cup.CupWidget` | 2×2, 4×2 (exact) | total + percent, remaining, bar, 2/4 cup buttons → `QuickLogHandler` (`DrinkLogSource.WIDGET`) |
| `ring.RingWidget` | 2×2 (exact) | per-drink hydration ring bitmap (`render.RingRenderer`), "34% / 918 ml" centre |
| `character.CharacterWidget` | 2×3 (exact) | the chosen companion in its habitat at today’s water level (`render.CharacterRenderer`) |
| `progress.ProgressWidget` | 4×1 | "918 ml • 34%", remaining, thin bar |

Tapping a widget body opens the app (launch intent). Colours come from the design-system theme
(`AppSettings.themeId` / `darkMode`); "system" carries day+night colours so the launcher switches
text/backgrounds live, bitmaps follow on the next refresh.

## Freshness
- While a Glance session runs, the widget collects the state flow directly.
- `update.WidgetUpdater.updateAll(context)` re-renders every placed widget (no-op when none).
- `update.DrinkLoggedReceiver` handles `com.wateri.action.DRINK_LOGGED` (notification quick-log).
- `update.WidgetRefreshWorker` — unique periodic WorkManager job every 30 min while a widget is placed.
- `update.WidgetSync.start()` — called once by `:app` startup: re-renders on every state change
  while the process lives (app logs/undo/goal/theme), schedules the worker, publishes generated
  previews on Android 15+.

The picker uses `previewLayout` on Android 12+ and `previewImage` vectors on earlier versions.
On Android 15+ `providePreview` renders `ui.WidgetSamples` for generated previews. Keep the
fallback layouts compatible with the system launcher. `WidgetPreviewTest` inflates each one
using `RemoteViews`. Resource names start with `widgets_`.

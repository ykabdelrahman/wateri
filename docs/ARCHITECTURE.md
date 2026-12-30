# Wateri architecture

Wateri is an offline Android app built with Kotlin, Jetpack Compose, a single activity, Hilt, Room and DataStore.

## Modules

| Module | Kind (convention plugin) | Responsibility |
|---|---|---|
| `:app` | `wateri.android.application` | `WateriApplication` (Hilt), `MainActivity`, root NavHost, manifest + permissions |
| `:core:model` | `wateri.jvm.library` | Immutable entities / value objects (`Milliliters`, `DrinkLog`, `Profile`, `ReminderSettings`…) |
| `:core:domain` | `wateri.jvm.library` | Use cases, pure engines (goal, reminders, achievements), repository interfaces |
| `:core:common` | `wateri.android.library` + `wateri.hilt` | `AppClock`, `DispatcherProvider`, formatters |
| `:core:data` | `wateri.android.library` + `wateri.hilt` | Room, DataStore, repository implementations, backup/CSV |
| `:core:designsystem` | `wateri.android.library.compose` | Theme tokens, reusable Compose components, Lottie/sound wrappers |
| `:core:notifications` | `wateri.android.library` + `wateri.hilt` | Channels, exact-alarm scheduler, receivers, reminder notification |
| `:feature:*` | `wateri.android.feature` | One user-facing area each: onboarding, home, log, history, achievements, settings, widgets |

## Layering rules

```
model  ←  domain  ←  data
  ↑         ↑         ↑
designsystem  ←  feature  ←  app
```

- Dependencies point one way: **model ← domain ← data ← feature ← app** (`←` = "is used by").
- `:core:model` and `:core:domain` are pure Kotlin/JVM: no Android imports, ever. Domain takes a
  `java.time.Clock`; Android code uses `AppClock` from `:core:common`.
- Features talk to **domain** (use cases / repository interfaces), never to Room/DataStore types.
  `:core:data` binds the implementations with Hilt; only `:app` (and tests) depend on `:core:data`.
- `:core:designsystem` depends only on `:core:model` — never on domain or data.
- Features never depend on other features. Cross-feature navigation goes through routes wired in `:app`.

## Code rules

- One responsibility per file; keep files **≤ ~250 lines** (split before that).
- Screens: `XxxScreen` (ViewModel/state wiring) → `XxxContent` (stateless UI, previewable) → small components.
- ViewModels expose a single `StateFlow<XxxUiState>` and take events as functions.
- Every domain engine is unit-tested (JUnit4 + Truth; Turbine for flows; MockK only at boundaries).
- `./gradlew check` runs unit tests + ktlint (`android_studio` style, config in `.editorconfig`).
  Auto-fix with `./gradlew ktlintFormat`.

## Naming

| Thing | Convention | Example |
|---|---|---|
| Package | `com.wateri.<module path>` (derived automatically) | `com.wateri.feature.home` |
| Composables | PascalCase nouns | `QuickCups`, `HomeContent` |
| Screen / state / VM | `XxxScreen`, `XxxUiState`, `XxxViewModel` | `HomeViewModel` |
| Use cases | verb phrase + `UseCase`, `operator fun invoke` | `LogDrinkUseCase` |
| Repositories | `XxxRepository` (interface in domain), `RoomXxxRepository` / `DataStoreXxxRepository` (impl in data) | |
| Nav routes | `@Serializable` `XxxRoute`, builder `NavGraphBuilder.xxxScreen()` | `HomeRoute` |
| Tests | `XxxTest`, backtick sentence names | `` `rejects unsupported interval` `` |

## Adding a module

1. Add one line to the `modules` list in `settings.gradle.kts`, e.g. `":feature:insights",`.
2. Create `feature/insights/build.gradle.kts`:
   ```kotlin
   plugins {
       alias(libs.plugins.wateri.android.feature)
   }
   ```
3. Put code under `src/main/kotlin/com/wateri/feature/insights/`. The namespace is derived from the
   path; no `android {}` block is needed.
4. New third-party library? Add it to `gradle/libs.versions.toml` first, then reference `libs.…`.

## Build

```
./gradlew :app:assembleDebug          # debug APK -> app/build/outputs/apk/debug/
./gradlew check                       # unit tests + ktlint, all modules
./gradlew :core:common:test           # one module's tests
./gradlew :app:assembleRelease        # R8-shrunk APK -> app/build/outputs/apk/release/
```

The version lives in `gradle.properties` (`wateri.versionName`, `wateri.versionCode`). Release builds keep
the shrinker on (`app/proguard-rules.pro` explains every rule) and are signed from `keystore.properties`,
falling back to the debug key when it is absent (`tools/release/make-keystore.sh`). Device checks: `docs/TESTING.md`.

Machine limits: `org.gradle.workers.max=2`, `-Xmx2g`; configuration cache and build cache are on.
Convention plugins live in `build-logic/convention` (composite build).

## Toolchain

Gradle 9.8.2 · AGP 9.4.1 (built-in Kotlin, new DSL) · Kotlin 2.4.21 · KSP 2.3.12 · Hilt 2.60.1 ·
compileSdk/targetSdk 37, minSdk 26 · JDK 17. All library versions live in `gradle/libs.versions.toml`.

- **No `org.jetbrains.kotlin.android` plugin.** AGP 9 compiles Kotlin itself; the Kotlin jvmTarget
  follows `compileOptions.targetCompatibility` (17). Put Kotlin flags in a top-level
  `kotlin { compilerOptions { … } }` block; `kotlinOptions` and kapt don't exist — use KSP.
- Pure JVM modules still use `org.jetbrains.kotlin.jvm` (via `wateri.jvm.library`).
- `app/lint.xml` ignores `ObsoleteSdkInt` for `mipmap-anydpi-v26` only (aapt2 needs the `-v26`
  qualifier for `<adaptive-icon>`). `./gradlew check` is otherwise warning-free.
- Known: Gradle prints one deprecation (`Configuration.setVisible`, removed in Gradle 11). It comes
  from AGP 9.4.1's `BasePlugin`, not from this repo; it goes away with a future AGP.

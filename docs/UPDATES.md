# In-app updates

Wateri is not on Google Play, so it updates itself. Settings › About › **App updates** lets a user check for a
newer version, read its release notes, download the signed APK (with a progress bar and a SHA-256 check) and hand
it to Android's own installer. The flow is inspired by [Metrolist](https://github.com/metrolistgroup/metrolist)'s
GitHub-release updater, but it reads from Wateri's own site instead of a third party.

After setup, Wateri checks once when the app enters the foreground. Turn this off in Settings › About › App updates.
Manual checks remain available. A newer version opens a prompt on Home. Later dismisses it for this visit,
including rotations and tab changes. Reopening the app checks again. Automatic failures stay quiet.
Wateri never starts a download without a tap. Tracking works offline. See `docs/PRIVACY_POLICY.md`.

## The update feed

The app fetches a single JSON document:

```
GET https://wateri.vercel.app/update.json
```

```json
{
  "version": "1.0.0",
  "versionCode": 1,
  "sha256": "<lower-case hex SHA-256 of the APK>",
  "sizeBytes": 1234567,
  "notes": {
    "en": ["What changed, one short line per bullet"],
    "ar": ["ما الذي تغيّر، سطر قصير لكل نقطة"]
  }
}
```

| Field | Meaning |
|---|---|
| `version` | Marketing version of the newest release; also the APK file name. |
| `versionCode` | Monotonic code; the app offers the update only when it is **greater** than the installed `versionCode`. |
| `sha256` | Lower-case hex SHA-256 of the published APK. Verified after download; a mismatch is discarded, nothing installs. |
| `sizeBytes` | APK size, for the "download size" line and the progress bar. Optional (falls back to `Content-Length`). |
| `notes.en` / `notes.ar` | Release notes per language. Arabic devices show `ar`; everything else (and any empty list) falls back to `en`. |

Unknown fields are ignored, so the feed can carry extra keys (e.g. `publishedAt`) without breaking older apps.

The APK is downloaded from:

```
GET https://wateri.vercel.app/download/wateri-<version>.apk
```

These addresses live in `UpdateUrls` (`feature/settings/src/main/kotlin/.../update/UpdateManifest.kt`). The
`update.json` feed and the hosted APK are produced by the **`wateri-site`** repository, not this one.

## Security

Two independent checks protect the user:

1. **SHA-256.** The download is hashed as it is written and compared to `sha256` from the feed. A corrupted or
   tampered file is deleted and never reaches the installer (`UpdateService.downloadApk`).
2. **Signature (enforced by Android).** Android installs an update over the existing app only when it is signed
   with the **same key**. An APK signed with any other key is refused by the system installer regardless of its
   hash. This is the real anti-tamper guarantee; the SHA-256 guards against a corrupted or swapped download. See
   `docs/RELEASE.md` for the signing key.

The app never installs anything silently: `ApkInstaller` opens the system "install this update?" dialog, which the
user confirms. The `REQUEST_INSTALL_PACKAGES` and `INTERNET` permissions are declared in
`feature/settings/src/main/AndroidManifest.xml` (and mirrored in the app manifest for visibility).

## Publishing a new version

1. Build and sign the release APK as in `docs/RELEASE.md` (same key as before, or in-place updates break).
2. Copy it into `wateri-site/public/download/wateri-<version>.apk` and prepend the release in `site.config.mjs`
   with matching version, versionCode and bilingual notes.
3. Run `npm run verify-release` in that repo. The build generates `update.json` with the APK size and checksum.
4. Publish the site and check the feed and versioned APK together.

Until a release is actually published, a user who taps "Check for updates" simply sees "You have the latest
version" (or a network message if the feed is unreachable).

## Code map

| File | Role |
|---|---|
| `update/UpdateManifest.kt` | Feed model (`UpdateManifest`, `UpdateNotes`), URLs, `UpdateCheck.isNewer`. |
| `update/UpdateService.kt` | `HttpUpdateService`: fetch the feed and download + verify the APK over `HttpURLConnection` (no HTTP library). |
| `update/UpdateEnvironment.kt` | Installed version code, app language, download location; `ApkInstaller`; Hilt bindings. |
| `update/UpdateViewModel.kt` | The shared launch and manual state machine (Idle → Checking → Available → Downloading → ReadyToInstall / UpToDate / Failed). |
| `update/UpdateContent.kt`, `update/UpdateScreen.kt` | The screen and its binding. |

## Tests

`./gradlew :feature:settings:testDebugUnitTest` covers the pure rules (version compare, URL building, notes
language fallback, feed parsing, SHA-256 hashing, size formatting), the view-model state machine with fakes
(up-to-date, available, network failure, progress, corrupt-then-retry) and the screen's per-phase content.

The real network path (actual HTTP fetch/download against `wateri.vercel.app`) is **not** exercised by unit tests —
`UpdateUrls` are fixed constants — so it should be smoke-tested on a device against a staging feed before release.

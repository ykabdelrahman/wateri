# Release signing

Release APKs are signed with Wateri's own key, not the debug key.

| What | Where | In git? |
|---|---|---|
| Keystore (PKCS12, alias `wateri`, RSA 4096, valid 10000 days) | `~/.wateri/release.jks` | no, outside the repo |
| `keystore.properties` (keystore path, alias, passwords) | repo root, plus a copy in `~/.wateri/` | no, gitignored |

`app/build.gradle.kts` reads `keystore.properties`; without it the release build falls back to the debug key,
which is fine for local testing but must never be distributed.

## Losing the keystore

Android only installs an update over an existing app when it is signed with the same key. If the keystore or
its password is lost, no future version can be installed as an update: every user would have to uninstall
(losing their data) and install a new app. There is no way to recover a lost key.

## Back it up

Copy the whole `~/.wateri/` folder (keystore and a copy of `keystore.properties` with the password) somewhere
safe, ideally two places: an encrypted USB drive and a password manager or encrypted cloud storage.

```bash
cp -a ~/.wateri /path/to/backup/wateri-signing
```

To restore on a new machine, copy the folder back to `~/.wateri/` and `keystore.properties` to the repo root.

## Tools

- `tools/release/make-keystore.sh` creates a new keystore and `keystore.properties` (refuses to overwrite either;
  generates a random 32-character password unless `WATERI_STORE_PASSWORD` is set). Only for a first setup.
- `tools/release/print-cert-fingerprint.sh [apk]` prints the signing certificate and its SHA-256 fingerprint
  (safe to share), by default for `app/build/outputs/apk/release/app-release.apk`.

## Building a release

```bash
./gradlew check :app:assembleRelease
tools/release/print-cert-fingerprint.sh
```

The certificate subject must be `CN=Wateri, O=Wateri, C=EG`, not `CN=Android Debug`.

## Official distribution

Official signed APKs are hosted at <https://wateri.vercel.app>. Android requires a higher
`wateri.versionCode` and the same signing key for an in-place upgrade.

The updater reads `update.json` from the website and verifies the downloaded APK against its
published checksum. See [UPDATES.md](UPDATES.md) for the release feed and publishing steps.
If you publish a fork, choose your own application ID, key and update endpoint.

## Startup profile

`app/src/release/generated/baselineProfiles` lists the code Android compiles when the app is installed, so the first
open does not run it interpreted. It is checked in: a release build needs no device. Record it again after changing
startup, Home or a tab:

```bash
tools/release/baseline-profile.sh build     # Gradle; then ./gradlew --stop and start a phone or emulator (API 33+)
tools/release/baseline-profile.sh record
```

## APK size

| Change | `app-release.apk` before | after | Delta |
|---|---|---|---|
| IBM Plex Sans Arabic Regular/SemiBold/Bold (730,148 bytes of TTF, deflated to 315,614) and its licence strings | 3,749,611 | 4,066,107 | +316,496 |

## Google Play bundle

Play only accepts Android App Bundles. Build one with:

```bash
./gradlew check :app:bundleRelease
```

The bundle lands at `app/build/outputs/bundle/release/app-release.aab`, signed with the release key from
`keystore.properties` (`*.aab` is gitignored). Store listing, Data safety and policy answers are in
the store listing; the privacy policy to host is [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

### Play App Signing

Play re-signs what it delivers to phones with an app signing key it holds. On the first upload, enrol in Play
App Signing and let Google generate the app signing key; the existing `~/.wateri/release.jks` then becomes
the **upload key**. Every later bundle must be signed with it. If the upload key is lost, Play Console can
reset it (Setup › App integrity › Upload key reset); the app signing key itself never leaves Google, so users
keep receiving updates.

Consequence: APKs installed from Play are signed with Google's key, not ours, so a sideloaded APK signed with
`release.jks` cannot update a Play install (and vice versa). The Play app signing certificate's SHA-256 is
shown under Setup › App integrity.

### Mapping file

R8 obfuscates the release build. Each build writes `app/build/outputs/mapping/release/mapping.txt`, which
only matches that exact build. AGP puts it inside the bundle (`BUNDLE-METADATA/com.android.tools.build.obfuscation/proguard.map`)
and Play picks it up automatically; if Play Console shows "no deobfuscation file" for a release, upload
`mapping.txt` by hand under App bundle explorer › Downloads › Assets. Without it Android Vitals shows
unreadable stack traces (`a.b.c`). Keep a copy per release next to the bundle:

```bash
mkdir -p ~/.wateri/releases/1.0.0
cp app/build/outputs/bundle/release/app-release.aab app/build/outputs/mapping/release/mapping.txt ~/.wateri/releases/1.0.0/
```

### Checking the bundle locally

[bundletool](https://github.com/google/bundletool/releases) turns the bundle into one universal APK, which is
roughly what a phone gets from Play:

```bash
java -jar bundletool.jar build-apks --mode=universal --bundle=app/build/outputs/bundle/release/app-release.aab --output=/tmp/wateri.apks
```

```bash
unzip -o /tmp/wateri.apks universal.apk -d /tmp/wateri-universal
```

```bash
adb install -r /tmp/wateri-universal/universal.apk
```

Without `--ks` bundletool signs with the debug keystore, so uninstall a release-signed Wateri first. Run the
release smoke test from [TESTING.md](TESTING.md) on it.

### Before each upload

1. Bump `wateri.versionCode` (Play rejects a code it has seen) and `wateri.versionName` in `gradle.properties`.
2. `./gradlew check :app:lintRelease :app:bundleRelease`.
3. Archive the `.aab` and `mapping.txt` as above, then upload the `.aab` to a testing track first.

# F-Droid submission

F-Droid’s [inclusion policy](https://f-droid.org/docs/Inclusion_Policy/) normally requires three months
of public development, with exceptions such as demonstrated users. Wateri’s public repository opened
in late December 2026. Recheck eligibility and the current policy around early April 2027.

## Build the candidate

Use the JDK and Android SDK in the [build instructions](../README.md#build-from-source).

```sh
./gradlew -Pwateri.fdroid=true :app:assembleRelease
```

The unsigned release APK is in `app/build/outputs/apk/release/`. The F-Droid build retains the
application ID `com.wateri.alarm`, removes the update prompt and settings screen, and removes
`INTERNET` and `REQUEST_INSTALL_PACKAGES` from the final manifest. Help and policy links open in
the browser. The regular website and GitHub builds use the existing app updater.

## Choose signing before submission

The [draft recipe](fdroid/com.wateri.alarm.yml) uses F-Droid signing by default. If it ships with
that key, Android requires a backup, reinstall, and restore to switch from the website or GitHub
APK. Use Wateri’s JSON backup to preserve history and settings.

For in-place upgrades across channels, first test the
[upstream-signed reproducible build](https://f-droid.org/docs/Reproducible_Builds/) path. Build the
F-Droid edition from the final tagged commit, sign that edition separately with the official Wateri
key, and publish it as a distinct release asset. Only after an independent F-Droid build verifies it
should the recipe point `Binaries` and `AllowedAPKSigningKeys` to that APK and certificate. The
standard APK includes the updater and therefore cannot serve as the reference binary for this recipe.

## Submit when eligible

1. Choose the first eligible release. Use a new tag for the chosen source commit and a higher
   Android version code for a new release. Keep the current `v1.0.0` tag intact.
2. Update the draft’s build commit, version name and version code. Add the corresponding Fastlane
   changelog under `fastlane/metadata/android/<locale>/changelogs/<versionCode>.txt`. The listing
   already has English and Arabic descriptions and English screenshots.
3. In a checkout of [fdroiddata](https://gitlab.com/fdroid/fdroiddata), put the recipe under
   `metadata/com.wateri.alarm.yml`. Run `fdroid lint com.wateri.alarm` and
   `fdroid build com.wateri.alarm:<versionCode>` using the F-Droid tooling and resolve any findings.
4. Open a merge request against fdroiddata and link the source tag. Mention the disabled updater
   and the chosen signing path. Follow the [submission guide](https://f-droid.org/docs/Submitting_to_F-Droid_Quick_Start_Guide/).

The recipe uses manual build additions so each version can be checked against the F-Droid build
environment before release. Tag checks read the app version from `gradle.properties`.

## Preparation check

F-Droid Server 2.4.6 linted the draft against fdroiddata's categories, scanned the
source, and ran a local `fdroid build --test --scan-binary` for version 1.0.0 (3).
The build used the local Android SDK and Gradle wrapper version. Its final APK kept the
expected application ID and omitted both updater permissions. The ordinary Android
debug build and the Settings unit tests passed as well.

The local Gradle build and the recipe build contained the same files. The only differing
file contents were the Git revision embedded by Android Gradle Plugin, because the two
builds used different revisions of the preparation branch. Build both reference APKs
from the identical release commit when testing upstream signing. The final release
still needs an independent reproducibility check before using the upstream-signing recipe.

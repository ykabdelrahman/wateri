<div align="center">
  <img src="docs/screens/wateri.png" alt="Wateri on Android showing daily progress, the drink logger, weekly history and badges" width="860">
  <h1>Wateri</h1>
  <p>A free, open-source water tracker and reminder for Android.</p>
  <p>
    <a href="https://wateri.vercel.app/#download"><strong>Download for Android</strong></a> ·
    <a href="https://wateri.vercel.app/">Website</a> ·
    <a href="https://wateri.vercel.app/privacy">Privacy</a> ·
    <a href="#support">Support</a> ·
    <a href="#contributing">Contribute</a>
  </p>
</div>

Pick a companion, set a daily goal and log drinks with a tap. Your companion fills up as you
make progress. Drink tracking and reminders work offline, with no account, ads or analytics in
the app. The optional updater checks the Wateri website for new versions.

## What you can do

- **Track your drinks.** Set your own goal, save your usual cups and log them from the app, a widget
  or a reminder. Edit past entries and undo accidental taps.
- **Make reminders fit your day.** Choose fixed times, repeating intervals or reminders based on
  how far behind you are. Pause reminders after a drink and stop them once you reach your goal.
- **See your habits.** Explore charts from a single day to a full year, follow streaks and earn badges.
- **Make it yours.** Choose from 24 companions, four themes and four widget styles. Use English or
  Arabic, light or dark mode, and millilitres or fluid ounces.
- **Take your data with you.** Export your history as CSV or save and restore a JSON backup.

[Companions](docs/screens/companions.png) · [Arabic and dark mode](docs/screens/night.png) ·
[Tablet](docs/screens/tablet.png) · [Large text](docs/screens/large-text.png)

## Install

Wateri supports **Android 8.0 and later**. Download the signed APK from the
[official website](https://wateri.vercel.app/#download) or
[GitHub Releases](https://github.com/ykabdelrahman/wateri/releases/latest), then open it on your phone. If Android asks
you to allow installs from your browser, follow the [installation guide](https://wateri.vercel.app/support).

To update from the app, open **Settings → About Wateri → App updates**. You can turn automatic
checks off there and still check manually.

## Build from source

Install **JDK 17** and the **Android 17 SDK platform (API 37)**. Set `JAVA_HOME` and
`ANDROID_HOME` for your machine, or open the project in Android Studio and configure the SDK there.
The Gradle wrapper handles the Gradle version.

```sh
./gradlew :app:assembleDebug
./gradlew check
```

Find the APK at `app/build/outputs/apk/debug/app-debug.apk`. For a connected emulator or test
device, run `./gradlew :app:installDebug`. The debug build uses the same application ID
(`com.wateri.alarm`) as the official app and a different signing key. Use a test device or
emulator if you already have the official app installed.

Wateri uses Kotlin, Jetpack Compose, Room, DataStore and Glance. Start with the
[architecture guide](docs/ARCHITECTURE.md) for module boundaries and [testing guide](docs/TESTING.md)
for device checks.

## Support

- [Installation and troubleshooting](https://wateri.vercel.app/support) covers setup, reminders and backups.
- [GitHub Q&A](https://github.com/ykabdelrahman/wateri/discussions/categories/q-a) is for questions about using Wateri.
- [GitHub Issues](https://github.com/ykabdelrahman/wateri/issues/new/choose) is for bug reports and feature requests.

If you’d like to support development, you can report a bug, help with a translation or contribute a fix.

## Contributing

Bug reports, translations, accessibility fixes and code contributions are welcome.
[Read the contributing guide](CONTRIBUTING.md) for the build and review workflow.
[Report security issues privately](SECURITY.md).

## F-Droid preparation

See the [F-Droid build and submission guide](docs/FDROID.md) for the store-managed build and
listing metadata.

## License

Wateri’s source code is released under the [MIT License](LICENSE). The original character art,
icons, animations and reminder sounds are dedicated to the public domain under
[CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/). Figtree and IBM Plex Sans Arabic
are distributed under the SIL Open Font License with their own notices.
[Figtree notice](core/designsystem/FONT_LICENSE_OFL.txt) ·
[IBM Plex Sans Arabic notice](core/designsystem/OFL-IBMPlexSansArabic.txt)

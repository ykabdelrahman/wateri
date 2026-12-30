# Localization

Wateri ships in English (default) and Arabic. Adding a language is a resources-only job: no Kotlin changes.
This page explains how the language is chosen, the rules for strings, and the steps to add a language.

## How the app language works

- **Choosing.** Settings → General → Language lists *System default* plus every tag in
  `settings_language_tags` (`feature/settings/.../values/strings_general.xml`), each named in its own language.
  On Android 13+ the same choice also appears in the system's *App languages* screen, fed by
  `app/src/main/res/xml/locales_config.xml` (`android:localeConfig` in the manifest).
- **Applying.** `core/common/.../locale/AppLocales.kt` sets the per-app locale through the platform
  `LocaleManager` on 13+ and `AppCompatDelegate.setApplicationLocales` on 8–12 (`MainActivity` is an
  `AppCompatActivity`, the theme a `Theme.AppCompat` child). Nothing wraps contexts by hand. On 8–12 the choice is
  also kept in a small `app_locale` preference and restored in `WateriApplication.onCreate`, because AppCompat
  loads its own copy only when an activity starts and a reminder can fire long before that.
- **Outside activities.** Receivers, Glance widgets and launcher shortcuts get a configuration context from
  `AppLocales.localized(context)`; formatters use `AppLocales.locale(context)` or `Locale.getDefault()` (kept in
  step on every version). After a language switch the activity is recreated and `LanguageRefresh` republishes
  widgets and shortcuts. Notification channel names update the next time a notification is posted.
  Every launcher shortcut is dynamic, "Log a drink" included: a manifest (`res/xml/shortcuts.xml`) shortcut's
  label is resolved by the launcher in the system language and ignores the per-app locale (S22 D7).
- **Percent inside a sentence.** Use `PercentFormatter.formatIsolated` when a percent sits inside a longer RTL
  string (Home's "250 مل • 13%"); it wraps the value in LRI … PDI so the sign stays after the number.
- **Digits.** Numbers are always shown with Latin digits (0–9). A language whose own digits are not Latin
  (Arabic) is stored as `ar-u-nu-latn`, so resources, `String.format` and `NumberFormat` agree with `java.time`
  (which prints Latin digits regardless) and a screen never mixes ٣ and 3. A language picked in the system
  screen as plain `ar` is moved onto `-u-nu-latn` when the app starts (`AppLocales.restore`). Switching Arabic
  to Eastern Arabic digits would mean dropping `latinDigits` in `AppLocales` and adding
  `.withDecimalStyle(DecimalStyle.of(locale))` to the date formatters.

## Rules for strings

- Every user-visible text lives in a module's `res/values/strings*.xml` and is read with `stringResource`,
  `pluralStringResource` or `getString`. Previews and the design gallery may use literals.
- Placeholders are positional: `%1$s`, `%2$d`, never `%s` / `%d`, so a translation can reorder them.
- Anything with a count uses `<plurals>`, even when English looks the same for all numbers ("Every %1$d min"):
  Arabic has six forms (zero, one, two, few, many, other). Format the count as an argument too.
- Pure formats and brand names are `translatable="false"` (`app_name`, `"%1$s %2$s"`, `"%1$d%%"`).
- Join lists with `ds_list_separator` (", " in English, "، " in Arabic) rather than a literal comma.
- Data stored in English stays English in the database (built-in drink names, default cups, the four default
  reminder messages) so backups and CSV keep working. They are translated for display:
  `DrinkNames` / `drinkName()` (`core/common/.../text`, `core/designsystem/.../text`), `DisplayNames` for view
  models, and `DefaultReminderTexts` for reminder messages. A name or message the user typed is shown as typed.
- Units: `UnitSymbols` / `unitSymbol()` read `common_unit_*`; never print `VolumeUnit.symbol` in UI.
- Dates and times: `DateTimeFormatter.ofLocalizedDate/Time(...).withLocale(locale)` or
  `DateFormat.getBestDateTimePattern(locale, skeleton)` with the composition's
  `LocalConfiguration.current.locales[0]`.

## Weekend and first day of the week

The weekend is not fixed to Saturday and Sunday. `core/common/.../locale/LocaleWeek.kt` reads ICU's week data
(`android.icu.util.Calendar.getInstance(ULocale).weekData`, CLDR): `en-US` rests on Saturday–Sunday and starts on
Sunday, `ar-JO` and `ar-EG` rest on Friday–Saturday and start on Saturday. `WeekendDays` (injectable) gives the
same for the app locale outside a composition.

- **Region.** ICU needs a region. A locale without one (Arabic picked in our language list is plain `ar`) borrows
  the device region (`ar` on an `en-JO` phone is `ar-JO`); with no region anywhere, or if ICU fails, the weekend
  is Saturday–Sunday and the week starts on Sunday.
- **Reminder week days.** Settings › Reminders › Week days has *Every day*, *Weekdays* and *Weekends* shortcuts
  (`WeekDayPreset`) built from the locale's weekend. They store the explicit day set, and the firing gate only
  ever checks that set, so a saved filter is never rewritten by a language or region change. A stored set is
  shown by a preset name only while it equals that preset today: a Saturday–Sunday "Weekends" saved under English
  reads "Sat, Sun" (السبت، الأحد) after switching to `ar-JO`.
- **Week order.** Day lists (the week-days switches, the "Mon, Wed, Fri" summary in short `TextStyle.SHORT`
  names) and History's week run from the *Week starts on* setting. Until app settings are first written, that
  setting is the locale's first day (`WateriPreferences`); installs that already stored a value keep it.

## Arabic font

Figtree has no Arabic glyphs. When the app language is Arabic, `WateriTheme` swaps the whole typography to
IBM Plex Sans Arabic (`wateriTypographyForLocale()`, `WateriTypography.Arabic`): same sizes and weights, all in
sp, letter spacing 0 (tracking breaks the cursive joins), and about 10% more line height for slots of 24 sp and
up, because Plex Arabic's ascenders and descenders are taller (its font line is 1.5 em against Figtree's 1.2).
Latin digits and words inside Arabic text also render in Plex, so a line never mixes two families.

- Bundled: `core/designsystem/src/main/res/font/ibm_plex_sans_arabic_{regular,semibold,bold}.ttf`, version
  1.005 from the IBM Plex release `@ibm/plex-sans-arabic@1.1.0` (https://github.com/IBM/plex), unmodified.
  Medium is left out to keep the size down; weight 500 resolves to Regular and 650 to Bold.
- Licence: SIL Open Font License 1.1, Copyright © 2017 IBM Corp. with Reserved Font Name "Plex"
  ([core/designsystem/OFL-IBMPlexSansArabic.txt](../core/designsystem/OFL-IBMPlexSansArabic.txt); a licence text
  cannot live in `res/font`, which only accepts fonts).
- Glance widgets and notifications use the system font in every language (they never used Figtree), so they are
  unchanged.

## RTL

Compose mirrors layouts on its own (`start`/`end`, `Arrangement.Start/End`, `Modifier.offset` all follow the
layout direction), so most screens need nothing. The deliberate exceptions:

- Directional icons (`ui_back`, `ui_chevron_left/right`, `ui_undo`) are `android:autoMirrored="true"`. Drink
  icons, characters and the backspace key are not mirrored.
- `NumberPad` is forced LTR (1 2 3 left to right, like the dialler).
- Charts (`BarChart`, `RulerPicker`) are drawn on a canvas and keep time / value increasing left to right,
  including their own labels.

## Adding a language

Example: French (`fr`).

1. For every module that has `src/main/res/values/strings*.xml`, create `src/main/res/values-fr/` and copy the
   files there. Skip entries marked `translatable="false"`.
2. Translate the text. Keep every `%1$s` / `%2$d`, the `#name`-style reminder tokens and "Wateri" as they are.
   For `<plurals>`, provide the quantities the language needs (French: one, many, other).
3. Add `<locale android:name="fr" />` to `app/src/main/res/xml/locales_config.xml`.
4. Add `"fr"` to `localeFilters` in `app/build.gradle.kts` (otherwise the APK strips the strings).
5. Add `<item>fr</item>` to `settings_language_tags` in `feature/settings/.../values/strings_general.xml`.
6. Run `./gradlew :app:testDebugUnitTest --tests '*LocalizationParityTest*'` (every key present, placeholders
   match) and `./gradlew :app:lintRelease` (`MissingTranslation`, `MissingQuantity`, `StringFormatMatches`).
7. On a phone, switch to the language in Settings and walk through onboarding, Home, Log, History, Achievements,
   Settings, a reminder notification and each widget. For an RTL language also check the items under RTL above.

## Checked only on a device

The unit tests and lint cover keys, placeholders and plural forms. These need eyes on a phone (screenshots in
Arabic):

- Arabic text in IBM Plex Sans Arabic: check line heights in fixed-height rows and the 19 sp pill labels.
- Mirroring: onboarding back arrow and pager swipe, settings chevrons, history period arrows and filter caret,
  the cup picker fan on Home, segmented tabs.
- Truncation: Arabic is often longer; notification quick-log buttons, widget labels, bottom bar tabs.
- Widgets keep the launcher's (system) layout direction, so on an English system with the app in Arabic the text
  is Arabic but the widget is laid out LTR.
- Per-app switching on Android 8–12 (AppCompat path) and from the system *App languages* screen on 13+, including
  how that screen labels `ar-u-nu-latn`.

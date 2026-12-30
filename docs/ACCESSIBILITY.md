# Accessibility

Wateri should work with TalkBack, at the largest font size and with animations removed. This page is the
checklist for new UI, what the automated tests cover, and how to verify the rest on a phone.

## Checklist for new UI

**Semantics**

- Every `Icon` / `Image` either has a meaningful `contentDescription`, or `null` when a visible label next to it
  already says the same thing. Icon-only buttons put the label on the clickable node
  (`.semantics { contentDescription = label }`), not on the icon.
- Custom tappables use `Modifier.wateriClickable(role = …)` (default `Role.Button`),
  `wateriSelectable(role = Role.RadioButton / Role.Tab)` or `wateriToggleable(role = Role.Switch /
  Role.Checkbox)`, never the plain `clickable` / `selectable` / `toggleable`: these keep the role and state but
  answer a touch with a press scale instead of the Material ripple (the grey "shadow" over a tapped tab). Put
  them before `clip` / `background` / `border`. A row with a switch is one toggleable node (`ToggleRow`), never a
  row plus a separate `Switch`; a second control in the row (a custom reminder's trash button) is its own 48 dp
  node passed as `ToggleRow(accessory = …)`; likewise a custom drink's edit button ("Edit Mint water") next to its
  checkbox row in Other Drinks. A chip that performs an action is an `ActionChip` (a button), not a
  `ChoiceChip` (a radio button). Material date/time pickers run with `LocalRippleConfiguration provides null`.
- A tile that shows several texts but does one thing gets one stop: `clearAndSetSemantics { contentDescription;
  role; onClick }` (see `GridCupTile`, `BadgeCell`). Cups read "Log 250 ml of Water".
- Progress visuals expose `progressBarRangeInfo` plus a spoken sentence: Home's hero says
  "920 ml of 2,700 ml, 34%". Values that change in place (the Log amount, the History period) are a
  `liveRegion = Polite`.
- The figure on Today announces the selected companion’s name and species. Its action opens the
  companion picker. The heading button keeps the separate “Choose a companion” label.
- Sliders and pickers set `stateDescription` to the formatted value (`FactorSheet` reads "×0.9", `RulerPicker`
  reads the weight), not the raw fraction.
- Screen titles and list section titles are `heading()` (`SectionHeader`, `SettingsScaffold`, `SheetHeader`).

**Touch targets**: 48 × 48 dp minimum. Small visuals keep their size inside a 48 dp box (`Box(Modifier.size(48.dp)
.wateriClickable…) { 30 dp circle }`) or use `Modifier.minimumInteractiveComponentSize()` (`ChoiceChip`, text
links such as "View all" and "Back to today").

**Font scale**

- All text sizes, line heights and letter spacing are `sp` (`TypographyUnitsTest`). Never mix `em` with `sp`:
  Material's text-field label animation crashes when it lerps between them.
- Text containers can grow with the font. For example, the height of `SegmentedTabs` follows
  the label’s line height.
- Hero figures inside fixed artwork (the Home ring number, the Log amount) use `style.capFontScale()`, which lets
  them grow to 1.3× and no further. Body copy is never capped.
- No `Modifier.size` on `Text`.
- At large font sizes, `SettingsRow` and `ToggleRow` put their value or switch below the title.
  Bottom sheets scroll within the space above the keyboard and navigation bar.
- The Today screen measures the header and drink tray before sizing its illustration. The tray
  can wrap the four cups into two rows. Undo remains visible while scrolling.
- Wide windows have a navigation rail, a separate drink tray and a side-by-side drink editor.
  Tall split views include the editable drink log below the quick cups. The live amount moves to
  the header when a small window can no longer show it above the keypad.
- In short landscape windows the time editor opens on the keyboard. Close and Done sit beside
  the hour and minute fields. Switching to the clock keeps the current selection.
- Chips and chart legends can wrap. `SegmentedTabs` can scroll horizontally. Crowded charts show
  fewer axis labels and keep the goal in the summary if its caption would cover a data point.

**Contrast** (WCAG AA, enforced by `core/designsystem/src/test/.../ContrastTest.kt` for every theme, light and dark)

- Body and label text meet 4.5:1 on the background, cards and secondary surfaces. This includes
  links, secondary buttons, selected controls and the white label on the primary button face.
- Large placeholder digits and UI icons such as chevrons and drag handles meet 3:1.
- A primary button has a solid face, a darker lower edge and a white label. Selected controls
  use white text in light mode and dark ink in dark mode.
- Custom colours tint drink illustrations. The label uses a separate text colour.

**Motion**: `WateriTheme.motion.reduced` is true while the system "Remove animations" switch is on
(`ANIMATOR_DURATION_SCALE == 0`) and follows it live. Under reduced motion decorative animation is skipped (water
waves and tilt, confetti, Lottie, companion movements and reactions, press scaling) and functional
changes snap to their end state (fill level, ring sweep, charts, pager).

## Automated checks

```bash
./gradlew :core:designsystem:testDebugUnitTest --tests '*ContrastTest*' --tests '*SemanticsTest*'
./gradlew :feature:home:testDebugUnitTest :feature:log:testDebugUnitTest :feature:settings:testDebugUnitTest --tests '*SemanticsTest*'
```

| Test | Asserts |
|---|---|
| `HomeSemanticsTest` | Character and ring heroes: one node "… of 2,700 ml, 34%" with progress range 0.34; ring and grid cups read "Log 250 ml of Water" and log on the click action; "Log a drink" and "Other drinks" are labelled buttons. |
| `LogSemanticsTest` | Title is a heading; Search / Close buttons labelled; the amount is one polite live region "Amount 250 ml of Water"; drink chips are selectable with Water selected; pad keys ("7", "Delete last digit") and Add are clickable. With large text in English and Arabic, Save changes fits beside a 48 dp delete button that opens a confirmation. |
| `SettingsSemanticsTest` | "Settings" and section titles are headings; navigation rows are clickable; Haptics is one toggleable node with role Switch that toggles `HAPTICS`; the search field is labelled. |
| `SelectorSemanticsTest` | SegmentedTabs segments are `Role.Tab` in a selectable group and move the selection on tap; ChoiceChip and the IconGrid / ColorGrid circles are radio buttons with a selected state; ActionChip is a button with no selected state; ToggleRow is one Switch node that toggles, with its accessory a separate button; SelectableOptionCard is a selected radio button. |
| `SettingsSelectorsSemanticsTest` | CheckRow reads as a radio button (or checkbox when `multiple`) and switches on tap; layout tiles are radio buttons; a custom reminder row is one Switch node and its trash button a separate button. |
| `ContrastTest` | The ratios above for Ocean, Mint, Coral and Grape, light and dark. |

## TalkBack verification on a phone

Install a debug build (`./gradlew :app:installDebug`), then on the phone:

1. Settings → Accessibility → TalkBack → on (or hold both volume keys for 3 s once the shortcut is set).
   Optional: TalkBack settings → Advanced → Developer settings → "Display speech output" shows what is spoken.
2. Navigate by swiping right/left; double-tap to activate; swipe up then right for the reading-controls menu
   (Headings, Controls).

Check, per screen:

- **Onboarding**: each step's title is announced first; Back is "Back, button"; the step bar says "Step n of m";
  the weight ruler says the value and adjusts with volume keys / swipe up-down; the permission step's buttons read
  their action.
- **Today** exposes a single total, goal and progress range. Each cup announces its name and amount.
  Log a cup and check that Undo is announced. Check the companion picker and reminder shortcuts.
- **Log a drink** announces the amount as it changes. Presets have selected states. Check that the date
  and time sheets take focus on open and return it to the original control on dismissal.
  When editing a drink, distinguish “Delete last digit” on the keypad from the button that opens
  the delete confirmation. In a narrow pane, the latter uses a trash icon labelled “Delete this drink?”.
- **History** announces period changes. The chart has a summary. The drink filter includes search,
  selection and a way to clear the filter.
- **Badges** read the title with the earned date or current progress. Check both tabs and details.
- **Reordering** works by drag, tapping the handle, keyboard and the Move up and Move down accessibility actions.
- **Settings**: headings navigation jumps between sections; switches read "on/off"; sheets (profile, factor,
  cup editor) focus their header first, then content, with Close and Done labelled; the factor slider reads "×0.9".
- **Bottom sheets and dialogs**: focus stays inside while open; Back/escape gesture closes; focus returns to the
  control that opened them. Sheets close by dragging down from the handle strip (or from content scrolled to its
  top) past 96 dp or with a downward fling; they never move above their resting place, so a finger held at the
  top cannot make them jitter. Once a release starts closing a sheet, further touches cannot stop it halfway.

Also check, with TalkBack off:

- **Font size**: Settings → Display → Font size at the maximum (and Display size large). Home's ring number and
  summary stay inside their areas; grid tiles grow instead of clipping; Settings rows, chips and buttons wrap or
  grow; nothing is cut off on Log's number pad.
- **Remove animations**: Settings → Accessibility → Remove animations on. Home water stands still (no waves or tilt);
  logging a drink jumps the level; no confetti or Lottie shine on goal/achievement; turning it off again resumes
  animation without restarting the app.
- **Switch Access / keyboard** (optional): every control is reachable and shows a focus indication.

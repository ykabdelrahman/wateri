# :feature:home

The Today tab shows daily progress, a companion or ring, one-tap favourites and the drink logger.
On wide screens the companion and quick-add tray sit side by side. On narrower screens or
with large type, the four quick-add cups can wrap into two rows. The Undo message follows
the visible edge of the tray. Permission and schedule changes update the delay warning.
The Grid layout puts the full cup list and editable drink log in one scrolling surface.
An increase in the logged total triggers a short splash, hearts, stars or bubbles for the chosen
companion. Reduced motion stops the response, idle movements and tilt.
`HomeRoute` provides callbacks to reminders, companions, cup settings and the logger.

- Results for Home go on Home's **back-stack entry** `savedStateHandle` (not the view model's own handle — they
  are different objects): `HomeRoute.UNLOCKED_ACHIEVEMENTS` (`ArrayList<String>` of `AchievementId` names, after
  Other Drinks or a launcher shortcut) and `HomeRoute.LOGGED_ELSEWHERE` (`[name, millilitres]`, after a launcher shortcut → snackbar).
- `HomeViewModel` → `HomeUiState` (built by the pure `HomeProgressMapper`); `HomeScreen` → `HomeContent`
  → `component/*`. Layouts: CHARACTER (default), RING, GRID (progress card, every cup as a tile, today's logs → edit), switched
  live from Settings; `HomeGridMapper` builds the grid state.
- `sensor/MotionSensors.kt`: one accelerometer listener for tilt + shake, only while resumed.
- Haptics go through `LocalWateriHaptics` (`:core:designsystem`), already gated by the Haptics setting; Home never
  reads the setting itself.
- The celebration sheet (`component/CelebrationSheet.kt`) uses the shared badge art and copy from
  `:core:designsystem` (`achievement.AchievementBadge`, `achievement.AchievementCopy`).

# :feature:log

Log a drink and edit-log screens share an illustrated drink carousel, a searchable catalogue,
common amounts, a number pad and date and time controls. Selecting a preset or starting to
type replaces the suggested amount. The confirmation shows the amount that counts toward the goal.
Wide screens put the keypad alongside the drink details. The current amount stays in the header
if it scrolls out of view. Search works with the keyboard open in either orientation.

- Routes: `OtherDrinksRoute`, `EditDrinkLogRoute(logId)`; builder `NavGraphBuilder.logScreens(onClose, onOutcome)`.
  Both are full-screen sheets that rise from the bottom.
- `onOutcome(LogOutcome)`: `Added(newAchievements = AchievementId names)`, `Saved`, `Deleted`. `:app` hands
  `Added.newAchievements` to Home for the celebration sheet.
- One `LogViewModel` serves both modes (edit when the nav args carry `logId`). `AmountInput` maps pad digits
  to volumes: ml for ml/L users, ounces for oz users. Edits and deletes go through
  `EditDrinkLogUseCase` / `ArchiveDrinkLogUseCase` (achievements re-evaluated, reminders re-planned).
- History (S5) opens an entry with `navController.navigate(EditDrinkLogRoute(log.id))`.

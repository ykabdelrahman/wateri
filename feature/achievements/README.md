# :feature:achievements

The Badges tab has a collection grid and a chronological list of earned badges, newest dates
first. The daily goal card tracks today’s progress. Tap any badge for its rule, progress
or unlock date and sharing options.

- Route: `AchievementsRoute`, builder `NavGraphBuilder.achievementsScreen()`.
- `AchievementsViewModel` → `AchievementsUiState` (built by the pure `AchievementsMapper`); `AchievementsScreen`
  → `AchievementsContent` → `component/BadgeCell`, `component/AchievementSheet`.
- Badge art and copy are shared with Home's celebration sheet: `AchievementBadge`, `AchievementBadges`,
  `AchievementCopy` in `:core:designsystem` (`achievement` package).
- `share/BadgeSharer` renders the badge to `cache/shared_badges/` and shares it through this module's own
  `BadgeFileProvider` (in `share/`) (authority `${applicationId}.achievements.share`).
- Resources are prefixed `achievements_`.

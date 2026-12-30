# :feature:history

History tab: Day / Week / Month / Year bar charts with a period navigator, averages and goal-met stats, a
drink-type donut, an optional drink filter, today's logs and the All logs screen (tap an entry to edit it).

- Routes: `HistoryRoute`, `AllLogsRoute`; builder
  `NavGraphBuilder.historyScreen(onLogDrink, onEditLog, onOpenAllLogs, onBack)` registers both.
- `HistoryViewModel` → `HistoryUiState` (pure `HistoryMapper` + `ChartBuilder`); `HistoryScreen` →
  `HistoryContent` → `component/*`; charts are drawn in `chart/` (`BarChart`, `DonutChart`, `ChartScale`).
- With a drink filter, totals, averages and the chart follow the filter; goal-met days and the best streak
  always count every drink, and the donut is hidden.
- Editing goes to `:feature:log` (`EditDrinkLogRoute(id)`), wired in `:app`.

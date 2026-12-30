# :feature:onboarding

The system launch screen shows the Wateri mark until settings load. The first run starts immediately at
welcome → skippable tour with a companion picker → name → gender → weight → activity →
climate → "Calculating daily goal" → goal reveal (manual goal + unit) → notification / exact-alarm
permissions → `CompleteOnboardingUseCase` → `onFinished()`.

- Route: `OnboardingRoute`, builder `NavGraphBuilder.onboardingScreen(onFinished)`.
- `OnboardingViewModel` owns the whole state machine (`OnboardingUiState`, `OnboardingStep`); the UI is
  `OnboardingScreen` → `OnboardingContent` → `step/*`.
- Uses `NotificationPermission` / `ExactAlarmPermission` from `:core:notifications`.

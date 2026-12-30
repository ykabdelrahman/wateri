# :core:common

Small Android-library utilities shared by data, notifications and features:

- `time/AppClock` — injectable "now" + zone (`SystemAppClock` default). Use it instead of
  `Instant.now()` so tests can pin time. (Named `AppClock` to avoid clashing with `java.time.Clock`;
  pure-JVM `:core:domain` takes a `java.time.Clock` instead.)
- `coroutines/DispatcherProvider` — injectable `main`/`io`/`default` dispatchers.
- `format/*Formatter` — locale-aware volume / weight / percent text.
- `di/CommonModule` — Hilt bindings for the above.

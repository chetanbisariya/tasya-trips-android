# AGENTS.md — Tasya Trips Android Rules
- Keep the app 100% offline-first with zero paid APIs and no `INTERNET` permission unless explicitly requested.
- Preserve Jetpack Compose Material 3 Maple/Crimson/Orange theme (`Theme.kt`) and Room persistence (`TasyaDatabase.kt`).
- Keep `EN`, `KN`, and `HI` string resources in sync whenever adding new UI labels.
- Verify changes with `./gradlew assembleDebug`.

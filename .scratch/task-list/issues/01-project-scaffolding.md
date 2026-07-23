# 01 — Project scaffolding & DI/token bootstrap

**What to build:** the foundational plumbing every other ticket needs — dependencies, DI bootstrap, and the stubbed user token — with nothing feature-visible yet beyond an empty scaffolded screen.

**Blocked by:** None — can start immediately.

**Status:** ready-for-agent

- [ ] `gradle/libs.versions.toml` has entries for Koin (core + androidx compose), Retrofit + kotlinx-serialization converter, Room (+ KSP), kotlinx.serialization, Navigation Compose, and DataStore Preferences
- [ ] Koin is started from an `Application` class registered in the manifest
- [ ] A stubbed user token (UUID) is generated once on first install and persisted in DataStore Preferences; reading it again returns the same value
- [ ] `MainActivity` hosts a single-destination `NavHost`
- [ ] A reusable top app bar composable exists: app name centered, an empty/placeholder action slot on the right
- [ ] App builds (`./gradlew assembleDebug`) and launches to a blank scaffolded screen without crashing
- [ ] A unit test verifies the token is generated once and persists across reads

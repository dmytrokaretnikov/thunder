# 25 — Extract :core module

**What to build:** Move all shared infrastructure — database, DI, navigation, theme, token, and shared UI components — from `:app` into the `:core` module. The app should behave identically after this change.

**Blocked by:** 24

**Status:** ready-for-agent

- [ ] The following packages are moved to `:core`: `core/database`, `core/di`, `core/navigation`, `core/theme`, `core/token`, `core/ui`
- [ ] All imports in `:app` and `:feature:tasklist` are updated
- [ ] Koin modules are re-wired so DI still initialises correctly from `ThunderApplication`
- [ ] `./gradlew assembleDebug` passes
- [ ] `./gradlew test` passes with no test deletions

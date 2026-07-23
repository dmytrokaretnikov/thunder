# 26 — Extract :feature:tasklist module

**What to build:** Move everything under `feature/tasklist/` from `:app` into `:feature:tasklist`. After this, `:app` is a thin shell containing only `MainActivity` and `ThunderApplication`.

**Blocked by:** 25

**Status:** ready-for-agent

- [ ] All of `feature/tasklist/` (data, domain, presentation) lives in `:feature:tasklist`
- [ ] `:feature:tasklist` declares its own dependencies (Room, Retrofit, Koin, Compose, etc.)
- [ ] `:app` depends on `:core` and `:feature:tasklist`; it contains only `MainActivity` and `ThunderApplication`
- [ ] Navigation from `:core` wires up the tasklist screen correctly
- [ ] `./gradlew assembleDebug` passes
- [ ] `./gradlew test` passes with no test deletions

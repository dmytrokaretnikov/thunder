# 24 — Create :core and :feature:tasklist module scaffolding

**What to build:** Introduce two new empty Gradle modules — `:core` and `:feature:tasklist` — wired into the build system, so subsequent tickets can move files into them one at a time without touching the build graph.

**Blocked by:** 19, 20, 21, 22, 23 — wait for all UI and tooling tickets to land first to avoid mid-flight conflicts.

**Status:** ready-for-agent

- [ ] `:core` module exists with an `android.library` build file and correct namespace
- [ ] `:feature:tasklist` module exists with an `android.library` build file and correct namespace
- [ ] Both modules are declared in `settings.gradle.kts`
- [ ] `:app` declares both as dependencies
- [ ] `./gradlew assembleDebug` and `./gradlew test` pass with no source moved yet

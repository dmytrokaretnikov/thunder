# CLAUDE.md

## Build & test
- Build: `./gradlew assembleDebug`
- Unit tests: `./gradlew test`
- Instrumented tests: `./gradlew connectedAndroidTest` (needs a device/emulator — the `android` MCP gives ADB access for this)
- Lint: `./gradlew ktlintCheck` / `./gradlew ktlintFormat` (or `make ktlint`)
- Coverage: `./gradlew jacocoAggregateReport` (or `make coverage`) — aggregates across `:app`, `:core`, `:feature:tasklist`; opens HTML report

## One-time setup
Run `git config core.hooksPath .githooks` — enables the pre-commit hook that auto-formats with ktlint and runs unit tests before each commit.

## SDK versions
Defined in `app/build.gradle.kts` (minSdk, targetSdk, compileSdk) — that file is the source of truth, don't hardcode these numbers elsewhere.

## Known gotcha
The `release` build type has `optimization.enable = false` in `app/build.gradle.kts` — R8 shrinking/obfuscation is currently OFF for release builds. Don't assume release builds are minified.

Additional rules live in `.claude/rules/` and load automatically alongside this file.

## Agent skills

### Issue tracker

Issues and specs are tracked as local markdown files under `.scratch/<feature-slug>/`. See `docs/agents/issue-tracker.md`.

### Domain docs

Single-context layout — `CONTEXT.md` + `docs/adr/` at the repo root. See `docs/agents/domain.md`.

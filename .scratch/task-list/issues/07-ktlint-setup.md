# 07 — ktlint setup + pre-commit hook

**What to build:** ktlint wired into the Gradle build with the default ruleset, the whole repo reformatted to match it, and a checked-in git hook that blocks commits failing lint or unit tests.

**Blocked by:** none

**Status:** ready-for-agent

- [x] `org.jlleitschuh.gradle.ktlint` plugin applied (root + `:app`), default `standard` ruleset, no `.editorconfig` overrides
- [x] `./gradlew ktlintFormat` run once over the existing codebase so the baseline is clean
- [x] `.githooks/pre-commit` checked into the repo: runs `./gradlew ktlintCheck test`, aborts the commit on failure
- [x] `.githooks/` setup documented (README or CLAUDE.md note): `git config core.hooksPath .githooks`
- [x] `./gradlew ktlintCheck` and `./gradlew test` both pass on the reformatted baseline

## Commaments

The first pass applied the ktlint plugin to `:app` but left it `apply false` at root, so root-level
`build.gradle.kts`/`settings.gradle.kts` were never actually linted/formatted (caught in code
review — fixed, now applied at root too).

"No `.editorconfig` overrides" needs one caveat, missed in the original wording: the `standard`
ruleset's function-naming rule doesn't know `@Composable` functions are conventionally PascalCase,
so every composable in the codebase would fail without an opt-out. Added
`ktlint_function_naming_ignore_when_annotated_with = Composable` to `.editorconfig` — a necessary
exception for a Compose codebase, not a style preference, per the grilling session's "no overrides
unless something conflicts" intent.

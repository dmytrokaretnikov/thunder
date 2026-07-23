# 07 — ktlint setup + pre-commit hook

**What to build:** ktlint wired into the Gradle build with the default ruleset, the whole repo reformatted to match it, and a checked-in git hook that blocks commits failing lint or unit tests.

**Blocked by:** none

**Status:** ready-for-agent

- [ ] `org.jlleitschuh.gradle.ktlint` plugin applied (root + `:app`), default `standard` ruleset, no `.editorconfig` overrides
- [ ] `./gradlew ktlintFormat` run once over the existing codebase so the baseline is clean
- [ ] `.githooks/pre-commit` checked into the repo: runs `./gradlew ktlintCheck test`, aborts the commit on failure
- [ ] `.githooks/` setup documented (README or CLAUDE.md note): `git config core.hooksPath .githooks`
- [ ] `./gradlew ktlintCheck` and `./gradlew test` both pass on the reformatted baseline

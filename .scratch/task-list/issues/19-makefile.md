# 19 — Add Makefile

**What to build:** A `Makefile` at the repo root giving developers short, memorable commands for the three most common quality tasks — formatting, testing, and coverage — without needing to remember Gradle task names.

**Blocked by:** None — can start immediately.

**Status:** ready-for-agent

- [ ] `make ktlint` runs ktlint auto-format across the project
- [ ] `make test` runs unit tests
- [ ] `make coverage` generates the JaCoCo HTML/XML report
- [ ] Each target delegates to the existing Gradle task (no logic duplication)

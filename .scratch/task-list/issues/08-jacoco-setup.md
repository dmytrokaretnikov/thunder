# 08 — JaCoCo coverage report

**What to build:** a Gradle task producing an HTML/XML unit-test coverage report. Report only — no enforced minimum.

**Blocked by:** 07 — ktlint setup + pre-commit hook

**Status:** ready-for-agent

- [ ] JaCoCo plugin applied to `:app`, configured against the unit test task (`testDebugUnitTest` or equivalent)
- [ ] `./gradlew jacocoTestReport` (or equivalent task name) produces an HTML report under `app/build/reports/jacoco/`
- [ ] No `jacocoTestCoverageVerification` / minimum-threshold rule added

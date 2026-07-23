# Thunder

A personal task manager for Android. Create, edit, complete, and delete tasks, synced against a (currently stubbed) backend.

## Tech stack

| Layer | Library |
|---|---|
| UI | Jetpack Compose + Material 3 |
| State | ViewModel + `StateFlow` |
| Navigation | Navigation Compose |
| DI | Koin |
| Local storage | Room |
| Network | Retrofit + kotlinx.serialization |
| Preferences | Jetpack DataStore |
| Language | Kotlin |

**minSdk 26 · targetSdk 36 · compileSdk 37**

## Module structure

```
:app                  — MainActivity + ThunderApplication (Koin init)
:core                 — theme, DataStore token/preferences, shared UI components
:feature:tasklist     — Room DB, Retrofit layer, repository, domain model, Compose screens
```

## Build

```bash
./gradlew assembleDebug
```

## Tests

```bash
./gradlew test          # unit tests
make coverage           # JaCoCo HTML report → app/build/reports/jacoco/
```

Lint:

```bash
make ktlint             # format + check
```

## First-time setup

```bash
git config core.hooksPath .githooks
```

Enables the pre-commit hook that auto-formats with ktlint and runs unit tests before each commit.

## Architecture

Clean architecture within each Gradle module (`data` → `domain` → `presentation`).

**Sync model (ADR-0002):** create is blocking (no local row until POST succeeds); toggle-complete and delete are optimistic (applied to Room immediately, rolled back on network failure).

**Network:** a fake implementation of the API interface (ADR-0004) introduces 300–800 ms artificial delay and ~15 % random failure. Swapping to a real backend is a one-line Koin binding change.

**Offline list:** Room is the single source of truth; `GET /tasks` triggers a replace-all reconciliation (ADR-0003) on app start and on scroll-to-bottom.

See [`docs/adr/`](docs/adr/) for all architectural decisions and [`CONTEXT.md`](CONTEXT.md) for domain vocabulary.

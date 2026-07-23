# Thunder

A personal task manager for Android. Create, edit, complete, and delete tasks, synced against a (currently stubbed) backend.

<img src="docs/assets/screenshot.png" alt="Task list screen" width="300">

## Tech stack

| Layer | Library |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Architecture | MVI (`MviViewModel` + `StateFlow`) |
| Navigation | Navigation Compose |
| DI | Koin |
| Local storage | Room |
| Network | Retrofit + kotlinx.serialization |
| Preferences | Jetpack DataStore |
| Language | Kotlin |

**minSdk 26 · targetSdk 36 · compileSdk 37**

## Module structure

```
:app
  MainActivity, ThunderApplication (Koin init), ThunderNavHost

:core
  MVI base — MviViewModel, UiState / UiIntent / UiEffect
  Domain   — Task, Priority, TaskRepository (interface)
  Data     — TaskEntity, TaskDao, TaskEntityMapper, ThunderDatabase
  Theme    — AppThemeViewModel, ThemeMode, ThemePreferenceRepository
  UI       — shared Compose components (SettingsDialog, ThunderTopAppBar)
  DI       — databaseModule, preferencesModule

:feature:tasklist
  Data         — TaskRepositoryImpl, remote API + DTOs (FakeTaskApiService)
  Presentation — TaskListScreen, TaskListViewModel (MVI), dialogs
  DI           — networkModule, repositoryModule, taskListViewModelModule
```

## Build

```bash
./gradlew assembleDebug
```

## Tests

```bash
./gradlew test          # unit tests
make coverage           # JaCoCo HTML report (aggregates :app + :core + :feature:tasklist)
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

The project uses **MVI (Model–View–Intent)** within a clean-architecture, multi-module layout.

```
UI (Compose)
  ↓  onIntent(…)
ViewModel extends MviViewModel<State, Intent, Effect>
  ↓  state: StateFlow<State>  /  effects: Flow<Effect>
Repository interface (domain port)
  ↓
RepositoryImpl  →  TaskDao (Room)  +  TaskApiService (Retrofit / Fake)
```

**Single state.** Every screen collects one `state: StateFlow<S>` from its ViewModel and dispatches all user actions as typed `Intent` values via `onIntent()`. One-shot side effects (snackbars, navigation) flow through a buffered `effects: Flow<E>` channel and are consumed exactly once.

**Sync model (ADR-0002):** create is blocking (no local row until POST succeeds); toggle-complete and delete are optimistic (applied to Room immediately, rolled back on network failure).

**Network:** a fake implementation of the API interface (ADR-0004) introduces 300–800 ms artificial delay and ~15 % random failure. Swapping to a real backend is a one-line Koin binding change.

**Offline list:** Room is the single source of truth; `GET /tasks` triggers a replace-all reconciliation (ADR-0003) on app start and on pull-to-refresh.

See [`docs/adr/`](docs/adr/) for all architectural decisions and [`CONTEXT.md`](CONTEXT.md) for domain vocabulary.

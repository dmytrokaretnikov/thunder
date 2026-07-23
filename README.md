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
  MVI base   — MviViewModel, UiState / UiIntent / UiEffect
  Domain     — Task, Priority, TaskRepository (interface)
  Use cases  — TaskUseCases (ObserveTasks, Refresh, Create, SetDone, Update, Delete)
  Theme      — AppThemeViewModel, ThemeMode, ThemePreferenceRepository
  UI         — shared Compose components (SettingsDialog, ThunderTopAppBar)
  DI         — preferencesModule, useCaseModule

:feature:tasklist
  Data         — TaskRepositoryImpl, TaskEntity/Dao/Mapper, ThunderDatabase
                 FakeTaskApiService (in-memory mock server)
  Presentation — TaskListScreen, TaskListViewModel (MVI), TaskListContract, dialogs
  DI           — databaseModule, networkModule, repositoryModule, taskListViewModelModule
  Schemas      — Room migration history (v1 → v2)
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
ViewModel  extends MviViewModel<State, Intent, Effect>
  ↓  state: StateFlow<State>  /  effects: Flow<Effect>
Use cases  (ObserveTasksUseCase, RefreshTasksUseCase, …)
  ↓
TaskRepository  interface (domain port)
  ↓
TaskRepositoryImpl  →  TaskDao (Room)  +  TaskApiService (Retrofit / Fake)
```

**Single state.** Every screen collects one `state: StateFlow<S>` from its ViewModel and dispatches all user actions as typed `Intent` values via `onIntent()`. One-shot side effects (snackbars, navigation) flow through a buffered `effects: Flow<E>` channel and are consumed exactly once.

**Use cases.** A thin use-case layer (`TaskUseCases`) sits between the ViewModel and the repository. Each use case is a plain Kotlin class with an `invoke` operator — no Android dependency — making business logic testable in isolation.

**Sync model (ADR-0002):** create is blocking (no local row until POST succeeds); toggle-complete and delete are optimistic (applied to Room immediately, rolled back on network failure).

**Offline list.** Room is the single source of truth. On startup the ViewModel checks the DB via `observeTasks().first()`:

- **Cold start (empty DB):** calls `refresh()` — the fake server responds after 2 s with 4 seed tasks (priorities randomised).
- **Warm start (DB has tasks):** skips the server entirely and shows existing data immediately.
- **Pull-to-refresh:** always calls `refresh()` — the fake server re-randomises priorities, which makes the data visibly change and demonstrates sync working.

See [`docs/adr/`](docs/adr/) for all architectural decisions and [`CONTEXT.md`](CONTEXT.md) for domain vocabulary.

## Fake data layer

There is no real backend. Two fake implementations stand in:

### `FakeTaskApiService` — runtime mock server

Lives in `:feature:tasklist` (production source set, bound by Koin). It keeps an in-memory list of the 4 seed tasks and simulates latency and failures:

| Operation | Delay | Failure rate |
|---|---|---|
| `getTasks` | fixed **2 s** | ~15 % |
| `createTask`, `updateTask`, `deleteTask`, `setDone` | 300–800 ms random | ~15 % |

On every `getTasks` call each task's priority is **randomly reassigned** (Low / Medium / High). This makes pull-to-refresh produce visibly changed data without needing a real server.

Swapping to a real Retrofit-backed service is a one-line Koin binding change in `NetworkModule.kt`.

### `FakeTaskRepository` — unit-test double

Lives in `:feature:tasklist` (test source set only, never shipped). Used in ViewModel and repository unit tests. Key properties:

```kotlin
class FakeTaskRepository(
    serverTasks: List<Task> = emptyList(), // pre-loaded server state
) : TaskRepository {
    var nextRefreshResult: Result<Unit>  // control success / failure
    var nextCreateResult:  Result<Unit>
    var createGate: CompletableDeferred<Unit>? // pause create mid-flight
    var updateGate: CompletableDeferred<Unit>? // pause update mid-flight
    var refreshCallCount: Int            // assert call counts
    // …
}
```

`serverTasks` is only transferred to the observable state when `refresh()` is called — meaning `observeTasks()` starts empty regardless of what `serverTasks` holds. Tests that need pre-populated data must call `refresh()` or manipulate the `tasks` MutableStateFlow directly.

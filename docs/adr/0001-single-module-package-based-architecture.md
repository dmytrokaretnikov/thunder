# Multi-module, package-based clean architecture

**Status:** accepted (updated — ThunderDatabase moved from `:core` → `:feature:tasklist`)

Thunder is structured as three Gradle modules:

- **`:app`** — thin shell: `MainActivity`, `ThunderApplication` (Koin init), and `ThunderNavHost`
  (navigation graph lives here to avoid a circular `:core` → `:feature` dependency).
- **`:core`** — shared infrastructure and domain primitives:
  - MVI base (`MviViewModel`, `UiState`, `UiIntent`, `UiEffect`)
  - Domain model — `Task`, `Priority`, `TaskRepository` interface
  - Use cases — `TaskUseCases` wrapper + individual use-case classes
  - Theme — `AppThemeViewModel`, `ThemeMode`, `ThemePreferenceRepository`
  - Shared UI — `ThunderTopAppBar`, `SettingsDialog`
  - DI — `preferencesModule`, `useCaseModule`
- **`:feature:tasklist`** — the task-list feature:
  - Data — `TaskRepositoryImpl`, `TaskEntity`, `TaskDao`, `TaskEntityMapper`,
    `ThunderDatabase` (Room DB definition + migrations + schema history),
    remote API + DTOs (`FakeTaskApiService`, Retrofit shape)
  - Presentation — `TaskListScreen`, `TaskListViewModel` (MVI),
    `TaskListContract` (State / Intent / Effect), dialogs
  - DI — `databaseModule`, `networkModule`, `repositoryModule`, `taskListViewModelModule`

Package structure within each module mirrors clean-architecture layers (`data`, `domain`, `presentation`).

**Dependency direction:** `:app` → `:core` + `:feature:tasklist`; `:feature:tasklist` → `:core`.
`:core` has no dependency on any feature module.

**Why `ThunderDatabase` lives in `:feature:tasklist`** — it currently only aggregates
`TaskEntity` / `TaskDao`, both of which already live in that module. Moving the `@Database`
class there avoids `:core` needing to import `:feature` types (wrong dependency direction).
When a second feature is added and its entities must be included in the same database, the
class should move up to `:app` (the only module that depends on all features).

If a second feature is added, it gets its own `:feature:<name>` module following the same
pattern; domain types shared between features should be promoted to `:core`.

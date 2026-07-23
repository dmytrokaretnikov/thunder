# Multi-module, package-based clean architecture

**Status:** accepted (updated after MVI migration)

Thunder is structured as three Gradle modules:

- **`:app`** — thin shell: `MainActivity`, `ThunderApplication` (Koin init), and `ThunderNavHost` (navigation graph lives here to avoid a circular `:core` → `:feature` dependency).
- **`:core`** — shared infrastructure and domain primitives:
  - MVI base (`MviViewModel`, `UiState`, `UiIntent`, `UiEffect`)
  - Domain model — `Task`, `Priority`, `TaskRepository` interface
  - Local data layer — `TaskEntity`, `TaskDao`, `TaskEntityMapper`, `ThunderDatabase`
  - Theme — `AppThemeViewModel`, `ThemeMode`, `ThemePreferenceRepository`
  - Shared UI — `ThunderTopAppBar`, `SettingsDialog`
  - DI — `databaseModule`, `preferencesModule`
- **`:feature:tasklist`** — the task-list feature:
  - Data — `TaskRepositoryImpl`, remote API + DTOs (`FakeTaskApiService`, Retrofit shape)
  - Presentation — `TaskListScreen`, `TaskListViewModel` (MVI), `TaskListState/Intent/Effect`, dialogs
  - DI — `networkModule`, `repositoryModule`, `taskListViewModelModule`

Package structure within each module mirrors clean-architecture layers (`data`, `domain`, `presentation`). This split was introduced in tickets 24-26 once the codebase grew large enough that a logical boundary between shared infrastructure and feature code became worthwhile.

**Dependency direction:** `:app` → `:core` + `:feature:tasklist`; `:feature:tasklist` → `:core`. `:core` has no dependency on any feature module.

If a second feature is added, it gets its own `:feature:<name>` module following the same pattern; domain types it shares with other features should be promoted to `:core`.

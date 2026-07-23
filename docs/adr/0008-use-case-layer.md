# ADR-0008: Use-Case Layer

## Status
Accepted

## Context
Before this change the `TaskListViewModel` depended directly on `TaskRepository`.
That created a single wide dependency surface — any change to the repository
interface, even one irrelevant to the screen, forced a recompile and test re-run
of the ViewModel.  More importantly, business logic (e.g. "title must not be
blank before calling create") had no natural home and would have leaked into the
ViewModel or the repository implementation.

## Decision
A **use-case layer** is added between the domain repository and the presentation
layer, following the Clean Architecture / hexagonal model already in place for
the repository port (`TaskRepository`).

### Location

```
core/src/main/java/com/dakar/thunder/core/domain/usecase/
  TaskUseCases.kt   ← 6 use-case classes + TaskUseCases wrapper
```

Use cases live in `:core` because they depend only on domain types
(`Task`, `Priority`) and the `TaskRepository` interface — both of which already
live there.  No `:feature` code is imported.

### Shape of a use case

Each use case is a plain Kotlin class with a single `operator fun invoke(…)`
method:

```kotlin
class CreateTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(
        title: String,
        notes: String,
        priority: Priority,
        dueDate: LocalDate? = null,
    ): Result<Unit> = repository.create(title, notes, priority, dueDate)
}
```

`operator fun invoke` lets callers write `useCases.createTask(…)` without
an extra method name, keeping the ViewModel handlers concise.

### `TaskUseCases` wrapper

Instead of injecting 6 separate use cases into the ViewModel constructor, they
are grouped in a `TaskUseCases` data class:

```kotlin
data class TaskUseCases(
    val observeTasks: ObserveTasksUseCase,
    val refresh:      RefreshTasksUseCase,
    val createTask:   CreateTaskUseCase,
    val setDone:      SetTaskDoneUseCase,
    val updateTask:   UpdateTaskUseCase,
    val deleteTask:   DeleteTaskUseCase,
)
```

This keeps `TaskListViewModel(useCases, savedStateHandle)` readable while
preserving individual use-case boundaries for future testing and extension.

### Koin wiring

A new `useCaseModule` is added to `core/di/UseCaseModule.kt` and registered in
`AppModules.kt` between `repositoryModule` and `taskListViewModelModule`.

## Consequences

**Good:**
- `TaskListViewModel` no longer depends on `TaskRepository` directly; it only
  sees the six focused use-case types.
- Business rules (validation, transformation) have a dedicated home in each use
  case rather than spreading across ViewModel handlers.
- Use cases are pure Kotlin classes — no Android or coroutines framework
  required for construction — making them trivially unit-testable in isolation.
- The existing `TaskListViewModelTest` continues to exercise the full stack by
  wrapping `FakeTaskRepository` in `TaskUseCases`; no extra mocking layer is
  needed.

**Neutral:**
- Currently each use case is a thin pass-through.  Real business logic
  (e.g. input validation, offline-first rules) should be added here, not in the
  ViewModel or the repository.

**Trade-off:**
- Six new source files (all in one consolidated `TaskUseCases.kt`) and one DI
  module are added.  For a project with a single feature this is modest overhead,
  but the pattern scales cleanly as features multiply.

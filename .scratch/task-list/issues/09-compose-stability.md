# 09 — Compose stability: immutable collections

**What to build:** make the existing UI state Compose-stable so recomposition only happens when something actually changed. Standing rule for every ticket after this one.

**Blocked by:** 07 — ktlint setup + pre-commit hook

**Status:** ready-for-agent

- [ ] `kotlinx.collections.immutable` added to the version catalog + `:app` dependencies
- [ ] `TaskListUiState.Content.tasks` becomes `ImmutableList<Task>` (repository/ViewModel build it via `toImmutableList()`/`persistentListOf()`)
- [ ] `Task`, `TaskListUiState` (and its variants), `AddTaskUiState`, `EditTaskUiState` annotated `@Immutable`/`@Stable` as appropriate
- [ ] `TaskListViewModel`, `TaskListScreen`, `TaskListStateViews`, and existing tests updated to match the new types
- [ ] Existing unit tests pass unmodified in intent (only types change, not behavior)

# MVI architecture (Model–View–Intent)

**Status:** accepted

## Context

The project started with MVVM: each `ViewModel` exposed several independent `StateFlow` properties (one per sub-state) and public methods that the UI called directly. As the task-list screen grew — search, sort, add/edit dialogs, delete-undo, optimistic mutations — the ViewModel accumulated 8 separate state flows and 13 public methods. The UI collected them individually and called methods by name, creating an implicit contract that was easy to violate.

Pain points observed:

* Multiple `collectAsStateWithLifecycle` calls at the call site; easy to miss one.
* No guaranteed single source of truth — the UI could read state from multiple flows that were momentarily inconsistent.
* Side effects (delete-undo Snackbar) used a raw `Channel<Long>` with a bespoke ad-hoc pattern.
* No shared base for future ViewModels; each would reinvent the channel-for-effects pattern.

## Decision

Adopt **MVI** project-wide.

### Core contract (`core/mvi/MviViewModel`)

```
abstract class MviViewModel<S : UiState, I : UiIntent, E : UiEffect> : ViewModel()
    abstract val state: StateFlow<S>   // single source of truth
    val effects: Flow<E>               // one-shot side effects, buffered Channel
    abstract fun onIntent(intent: I)   // sole entry point for user actions
    protected fun sendEffect(effect: E)
```

Three marker interfaces (`UiState`, `UiIntent`, `UiEffect`) live alongside the base in `:core/mvi/`.

### Per-screen pattern

1. **State** — one `@Immutable data class` that holds all UI state for the screen.  
2. **Intent** — a `sealed interface` with one `data object` / `data class` per user action, replacing all public ViewModel methods.  
3. **Effect** — a `sealed interface` for one-shot events (Snackbar triggers, navigation) that must not survive resubscription.

### UI side

The Composable collects exactly one `viewModel.state` flow and handles `viewModel.effects` in a single `LaunchedEffect`. All user interactions call `viewModel.onIntent(…)`.

## Consequences

**Good:**
* The screen's full UI state is always consistent — one atomic snapshot.
* All user actions are expressed as data (`TaskListIntent.*`), making them easy to log, test, and replay.
* Side effects (`TaskListEffect.ShowDeleteSnackbar`) replace the old bespoke channel, following a standard pattern every future screen will reuse.
* Tests assert `viewModel.state.value.*` and call `viewModel.onIntent(…)` — no ViewModel-internal API surface.
* `AppThemeViewModel` migrated to the same base; all future ViewModels start from `MviViewModel`.

**Trade-offs:**
* Internal state combination is more verbose (`combine` chains) when the state is computed reactively from multiple upstream flows (e.g., repository + search + sort).
* Slightly more boilerplate per screen (Intent sealed class + Effect sealed class + State data class) compared to plain MVVM.

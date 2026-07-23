# Fake API implementation instead of an OkHttp interceptor

**Status:** accepted (updated — priorities randomised on `getTasks`, fixed 2 s delay, startup seeding added)

## Decision

The mock network layer is implemented as a standalone class (`FakeTaskApiService`) that
implements the same Kotlin interface as the real Retrofit-backed API service, bound in Koin
in place of it.  The real Retrofit service (with a live base URL and kotlinx.serialization
DTOs) exists in the codebase but is unused while there is no backend.  Swapping to a real
server is a one-line Koin binding change in `NetworkModule.kt`.

Unlike an OkHttp-interceptor approach, the fake implementation does not exercise real
request/response serialisation — that risk is deferred until a real backend exists.

## Behaviour

| Operation | Delay | Failure source |
|---|---|---|
| `getTasks` | fixed **2 000 ms** | `FailureSource` (~15 % by default) |
| `createTask` / `updateTask` / `deleteTask` / `setDone` | 300–800 ms random | same |

`getTasks` uses a fixed delay (rather than the random range used by mutations) so that the
loading indicator on cold start and pull-to-refresh has a predictable, demo-friendly
duration.

**Priority randomisation.** On every `getTasks` call, each returned task's priority field
is randomly reassigned to Low, Medium, or High.  The internal task list is not mutated —
only the returned DTOs differ.  This ensures that pull-to-refresh produces visibly different
data (demonstrating that sync is live) without requiring a real server.

## Startup seeding vs pull-to-refresh

`refresh()` in `TaskRepositoryImpl` always calls the server; it no longer short-circuits
when the database is populated.

The distinction between "seed on cold start" and "replace on pull-to-refresh" is enforced
in `TaskListViewModel.init`:

```kotlin
if (useCases.observeTasks().first().isEmpty()) {
    refresh()            // cold start — DB is empty, fetch the 4 seed tasks (2 s loading)
} else {
    hasSuccessfulFetch.value = true   // warm start — show DB tasks immediately, skip server
}
```

Manual pull-to-refresh (`TaskListIntent.Refresh`) always calls `refresh()`, which:

1. Hits `FakeTaskApiService.getTasks()` (2 s delay, priorities randomised).
2. Calls `dao.replaceAll(…)` with the new DTOs.
3. Room emits the updated list to all observers.

A failed `refresh()` returns `Result.failure` and leaves the database untouched.

# Task List App — Spec

Clean-architecture, multi-module (`:app` / `:core` / `:feature:tasklist`), package-based Android app. Koin for DI, Retrofit for the (currently stubbed) network layer, Room as the single source of truth, Compose + ViewModel for presentation, Material 3.

See [`CONTEXT.md`](../../CONTEXT.md) for domain vocabulary and `docs/adr/0001`–`0005` for the architectural decisions this spec assumes.

## Data model

**Task**: `id` (server-assigned), `title` (required, single line), `notes` (optional), `priority` (Low/Medium/High), `done` (Boolean), `createdAt`.

## Endpoints (real Retrofit interface + DTOs, kotlinx.serialization)

- `GET /tasks` — returns the full list. `Authorization` header carries a stubbed user token (UUID generated on first install, stored in Jetpack DataStore).
- `POST /task` — creates a task (JSON body). Server assigns `id`.
- `PUT /task` — updates a task by `id` (JSON body).
- `DELETE /task` — deletes a task; `id` passed via header.

## Mock network layer (ADR-0004)

A fake implementation of the API interface (not an interceptor/MockWebServer), bound via Koin instead of the real Retrofit-backed implementation.
- 300–800ms artificial delay on all calls.
- ~15% random failure on load/save.
- Failure source is constructor-injected (`Random`/`FailureSource`) so tests can force deterministic success/failure.
- The real Retrofit service + DTOs also exist (wired to a placeholder base URL) even though unused for now — swapping to a real backend is a one-line Koin binding change.

## Data layer

- Room is the single source of truth. Repository exposes `Flow<List<Task>>` backed by Room's DAO query. Flow only at the repository layer.
- The `TaskApiService` interface (real + fake) uses plain suspend functions that throw on failure — standard Retrofit idiom, needed so the real Retrofit-backed instance stays constructible without a custom `Result` call adapter. The **Repository** is the boundary that wraps calls in `kotlin.Result<T>` for the ViewModel.
- `GET /tasks` fires on app start, and again when the list is scrolled to the bottom (full refetch, not pagination).
- Reconciliation: replace-all in one Room transaction (ADR-0003).
- Create: blocking — no local Room row until POST succeeds; dialog shows a loading state during the call (ADR-0002).
- Toggle-complete and delete: optimistic — apply to Room immediately, roll back if the network call fails (ADR-0002).
- Swipe-to-delete shows a Snackbar with Undo; DELETE only fires if the Snackbar times out without Undo being tapped.
- List ordering: plain creation order (no grouping/sorting by done or priority).

## Presentation layer

- Reusable top app bar: app name centered, placeholder action button slot on the right.
- Task list screen: scrollable list, each row shows title, a priority indicator, and a completion switch. FAB (+) to add a task.
- List states: Loading, Empty, Content, Error — with stale-while-error behavior (cached tasks stay visible with a transient error banner/Snackbar on a failed background refresh; full-screen error state only when there's no cached data at all).
- Add/Edit dialog: one shared composable (title required single line, notes optional, priority 3-position segmented selector). Used for both creating a task and, pre-filled, editing an existing one — tapping a row reopens this same dialog, there is no separate detail screen.
  - **Edit save is blocking**, same interaction model as create: spinner in the dialog while PUT resolves, in-dialog error on failure. (The toggle switch and swipe gesture are the only optimistic interactions — see ADR-0002.)
- Jetpack Navigation Compose is installed with a single destination today (ADR-0005).

## DI (Koin)

Modules for network (real Retrofit service, DTOs, base URL + kotlinx.serialization converter; fake API bound in its place per ADR-0004), database (Room), repository, and ViewModel.

## Testing scope

Unit tests only, covering business logic and main functionality:
- Repository: reconciliation (replace-all), optimistic update/delete + rollback on failure, create-blocking flow.
- ViewModel: state transitions across Loading/Empty/Content/Error, stale-while-error behavior, optimistic toggle/delete + rollback surfaced to UI state.
- Fake API: delay behavior and deterministic failure injection via the injectable Random/FailureSource.

No Compose UI tests, no Room instrumented tests.

## Existing repo state (at spec time)

Bare Android skeleton — only `MainActivity` + Compose theme boilerplate exist. `namespace com.dakar.thunder`, `minSdk 26`, `targetSdk 36`, `compileSdk 37` (source of truth: `app/build.gradle.kts`). Version catalog at `gradle/libs.versions.toml` needs new entries for Koin, Retrofit, Room, kotlinx.serialization, Navigation Compose, DataStore.

## Tickets

1. `01-project-scaffolding.md` — Project scaffolding & DI/token bootstrap
2. `02-view-task-list.md` — View task list: read path, states, refresh
3. `03-create-task.md` — Create a task via the FAB dialog (blocking)
4. `04-toggle-complete.md` — Toggle-complete via switch (optimistic + rollback)
5. `05-edit-task.md` — Edit an existing task via the reused dialog (blocking)
6. `06-delete-task.md` — Swipe-to-delete with Snackbar undo (optimistic + rollback)

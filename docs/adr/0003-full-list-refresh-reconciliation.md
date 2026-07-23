# Full-list refresh with replace-all reconciliation

> **Note:** the original spec's "plain creation order, no grouping/sorting" ordering rule (adopted alongside this ADR) is superseded by [ADR-0006](0006-user-selectable-sort-modes.md). The replace-all reconciliation decision itself still holds.

`GET /tasks` always returns the entire list (no pagination) — scrolling to the bottom of
the list triggers a full refetch, not an incremental page load.  The repository reconciles
the response with Room by replacing the whole table in one transaction, rather than
diffing/upserting row by row.  This is simpler but means a refresh that lands while an
optimistic update/delete (ADR-0002) is in flight can overwrite that pending local change.
Accepted for now given the app's small task-list scale; revisit with diff/upsert if this
causes visible UI flicker or lost updates.

## Startup seeding

`refresh()` itself always calls the server unconditionally; the "skip if not empty" guard
was moved up to the call site.  On app launch, `TaskListViewModel` checks the DB snapshot
via `observeTasks().first()`:

- **Empty DB (cold start):** calls `refresh()` → 2 s loading spinner → 4 seed tasks written
  to Room, priorities randomised (see [ADR-0004](0004-fake-api-implementation-for-mock-network.md)).
- **Non-empty DB (warm start):** skips `refresh()` entirely; sets `hasSuccessfulFetch = true`
  so the existing task list is displayed immediately without any loading state.

This guarantees that user-edited tasks (created, renamed, or reordered in a previous session)
are never silently overwritten by the seed data on the next launch.

# Full-list refresh with replace-all reconciliation

> **Note:** the original spec's "plain creation order, no grouping/sorting" ordering rule (adopted alongside this ADR) is superseded by [ADR-0006](0006-user-selectable-sort-modes.md). The replace-all reconciliation decision itself still holds.

`GET /tasks` always returns the entire list (no pagination) — scrolling to the bottom of the list triggers a full refetch, not an incremental page load. The repository reconciles the response with Room by replacing the whole table in one transaction, rather than diffing/upserting row by row. This is simpler but means a refresh that lands while an optimistic update/delete (ADR-0002) is in flight can overwrite that pending local change. Accepted for now given the app's small task-list scale; revisit with diff/upsert if this causes visible UI flicker or lost updates.

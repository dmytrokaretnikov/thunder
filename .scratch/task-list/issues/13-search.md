# 13 — Search by title

**What to build:** a search icon on the right of the toolbar; tapping it swaps the app title for a text field and shows a close button; typing filters the visible list by title, live and debounced.

**Blocked by:** 09 — Compose stability: immutable collections

**Status:** ready-for-agent

- [ ] `ThunderTopAppBar` gains a search-icon action (right side); tapping it replaces the centered title with an `OutlinedTextField`/`TextField` and shows a close ("X") action in its place
- [ ] Query filtering is case-insensitive substring match on `task.title`, applied in the ViewModel (not the DAO)
- [ ] Filtering is live but debounced (~250–300ms) after the last keystroke before the list updates
- [ ] Closing search (X button) clears the query, restores the title, and shows the full (unfiltered) list
- [ ] Zero matches reuses the existing `EmptyState` composable — no new empty-search copy
- [ ] Unit tests: ViewModel filtering logic (substring match, empty query = unfiltered, debounce doesn't drop the final keystroke)

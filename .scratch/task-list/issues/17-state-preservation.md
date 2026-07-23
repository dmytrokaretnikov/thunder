# 17 — State preservation across process death

**What to build:** scroll position, search state, sort mode, and any open add/edit dialog (including its unsaved in-progress fields) survive process death, not just rotation.

**Blocked by:** 13 — Search by title, 14 — Sort modes (creation / priority / completion)

**Status:** ready-for-agent

- [ ] `TaskListViewModel` takes a `SavedStateHandle`, backing: search query, search-active flag, sort mode
- [ ] Scroll position (`LazyListState`) survives process death (`rememberSaveable`-backed `LazyListState`, or persisted index/offset in `SavedStateHandle`)
- [ ] Add/edit dialog open-state (which dialog, which task id if editing) survives process death; on restore, the dialog reopens
- [ ] In-progress unsaved title/notes/priority/due-date field values typed into an open dialog survive process death (`SavedStateHandle`-backed, not just `remember`)
- [ ] Manual verification: "Don't keep activities" developer option (or equivalent) round-trip for each of the above

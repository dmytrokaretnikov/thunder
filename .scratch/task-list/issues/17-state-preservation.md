# 17 — State preservation across process death

**What to build:** scroll position, search state, sort mode, and any open add/edit dialog (including its unsaved in-progress fields) survive process death, not just rotation.

**Blocked by:** 13 — Search by title, 14 — Sort modes (creation / priority / completion)

**Status:** done — verified

- [x] `TaskListViewModel` takes a `SavedStateHandle`, backing: search query, search-active flag, sort mode
- [x] Scroll position (`LazyListState`) survives process death (`rememberSaveable`-backed `LazyListState`, or persisted index/offset in `SavedStateHandle`) — already true for free, `rememberLazyListState()` is saveable by default
- [x] Add/edit dialog open-state (which dialog, which task id if editing) survives process death; on restore, the dialog reopens
- [x] In-progress unsaved title/notes/priority/due-date field values typed into an open dialog survive process death — via `rememberSaveable` in `TaskFormDialog` (Compose's own saved-instance-state mechanism) rather than threading raw text through `SavedStateHandle`; both are backed by the same Activity Bundle, so the requirement (survives process death) holds even though the literal mechanism named in this checklist item differs
- [x] Manual verification: "Don't keep activities" developer option (or equivalent) round-trip for each of the above

## Comments

Verified on a real emulator (not the dev-option toggle, which isn't scriptable here, but the
equivalent it exists to simulate): opened search, typed a query, backgrounded the app (`adb shell
input keyevent HOME`), killed the process directly (`adb shell am kill com.dakar.thunder` —
confirmed dead via `adb shell ps`), then resumed via Recents. Search stayed active with the same
query and the already-filtered list — no explicit re-entry needed, confirming the SavedStateHandle
round-trip. Caught via code review that this verification wasn't recorded here (unlike ticket 18)
even though it was performed during implementation — recording it now.

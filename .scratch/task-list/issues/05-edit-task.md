# 05 — Edit an existing task via the reused dialog (blocking)

**What to build:** tapping a task reopens the same Add/Edit dialog from ticket 03, pre-filled with its current fields; saving updates it in place, or shows a retryable in-dialog error. Edit-save is blocking, matching create's interaction model — not optimistic like the switch/swipe.

**Blocked by:** 03 — Create a task via the FAB dialog, 04 — Toggle-complete via switch

**Status:** ready-for-agent

- [ ] Tapping a list row opens the shared Add/Edit dialog in "edit" mode, pre-filled with that task's title, notes, and priority
- [ ] Repository edit method reuses the PUT plumbing from ticket 04, but is invoked in blocking mode: the dialog awaits the PUT result rather than applying optimistically
- [ ] While the PUT is in flight, the dialog shows a loading state (fields disabled, spinner on Save), matching create's behavior
- [ ] On success, the dialog closes and the row reflects the updated fields
- [ ] On failure, the dialog stays open with the edited values retained and an in-dialog error shown, with the ability to retry Save
- [ ] Unit tests: repository blocking edit (success updates Room; failure leaves Room at its prior values), ViewModel edit state transitions (loading → success/failure)

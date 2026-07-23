# 06 — Swipe-to-delete with Snackbar undo (optimistic + rollback)

**What to build:** swiping a row removes it immediately with an Undo window; letting the window expire deletes it for real (or restores it on the mock's occasional failure).

**Blocked by:** 02 — View task list: read path, states, refresh

**Status:** ready-for-agent

- [ ] Real Retrofit `DELETE /task` service method exists (id passed via header); fake API DELETE implementation added (same delay/failure behavior)
- [ ] Repository delete method: removes the row from Room immediately (optimistic), fires DELETE in the background, and re-inserts the row if DELETE fails
- [ ] Swipe gesture on a list row removes it from the visible list and shows a Snackbar with an "Undo" action
- [ ] Tapping Undo before the Snackbar times out restores the row and never calls DELETE
- [ ] Letting the Snackbar time out without tapping Undo fires the DELETE call
- [ ] If the background DELETE fails after the Snackbar has already expired, the row reappears in the list with an error surfaced (Snackbar)
- [ ] Unit tests: repository optimistic delete + rollback-on-failure, and the undo-vs-timeout branching logic (delete only fires after timeout, never after Undo)

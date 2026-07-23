# 04 — Toggle-complete via switch (optimistic + rollback)

**What to build:** tapping a task's completion switch flips it instantly; on the mock's occasional failure, it snaps back with a visible error (ADR-0002).

**Blocked by:** 02 — View task list: read path, states, refresh

**Status:** ready-for-agent

- [ ] Real Retrofit `PUT /task` service method + DTO exist (updates a task by id, JSON body); fake API PUT implementation added (same delay/failure behavior)
- [ ] Repository update method: applies the change to Room immediately (optimistic), fires PUT in the background, and reverts the Room row if PUT fails
- [ ] List row's completion switch is wired to the repository update method, toggling `done`
- [ ] On failure, the switch visibly reverts to its prior state and an error is surfaced (Snackbar)
- [ ] On success, no additional UI feedback beyond the switch staying in its new state
- [ ] Unit tests: repository optimistic update + rollback-on-failure (Room state before/after a forced failure), ViewModel surfacing the rollback error

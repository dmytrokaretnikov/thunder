# 03 — Create a task via the FAB dialog (blocking)

**What to build:** tapping the FAB, filling in the shared Add/Edit dialog, and saving adds a real task to the list — or shows a retryable in-dialog error on the mock's occasional failure. The task does not appear anywhere until the server confirms it (ADR-0002).

**Blocked by:** 02 — View task list: read path, states, refresh

**Status:** ready-for-agent

- [ ] Real Retrofit `POST /task` service method + request/response DTOs exist (JSON body); fake API POST implementation added alongside GET (same delay/failure behavior)
- [ ] Repository create method: calls POST, and only on success inserts the server-returned task into Room (no local row before confirmation)
- [ ] Shared Add/Edit dialog composable: title (required, single line), notes (optional), priority (3-position segmented selector Low/Medium/High)
- [ ] FAB on the list screen opens the dialog in "create" mode (empty fields)
- [ ] Save button is disabled until title is non-blank
- [ ] While the POST is in flight, the dialog shows a loading state (e.g. disabled fields + spinner on Save)
- [ ] On success, the dialog closes and the new task appears in the list
- [ ] On failure, the dialog stays open, fields remain as entered, and an in-dialog error is shown with the ability to retry Save
- [ ] Unit tests: repository create (success inserts into Room; failure leaves Room untouched), ViewModel create state transitions (loading → success/failure)

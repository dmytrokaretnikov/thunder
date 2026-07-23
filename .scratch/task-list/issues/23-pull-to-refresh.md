# 23 — Add pull-to-refresh to task list

**What to build:** Users can swipe down from the top of the task list to force a reload, following the standard Android pull-to-refresh pattern. The current bottom-scroll auto-reload trigger is removed.

**Blocked by:** None — can start immediately.

**Status:** ready-for-agent

- [ ] Swiping down on the task list triggers `viewModel.refresh()`
- [ ] A pull-to-refresh indicator is visible while the refresh is in progress
- [ ] The `isAtBottom` derived state and its `LaunchedEffect` are removed
- [ ] Pull-to-refresh is only available in the `Content` state (not Loading/Empty/Error)
- [ ] Existing refresh-on-error (retry button) is unaffected

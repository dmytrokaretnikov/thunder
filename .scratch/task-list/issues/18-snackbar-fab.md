# 18 — Snackbar/FAB bottom positioning

**What to build:** confirm the Snackbar renders at the bottom (already true), and make the FAB shift upward (not hide) while a Snackbar is showing.

**Blocked by:** 09 — Compose stability: immutable collections

**Status:** done — verified, no code change needed

- [x] Snackbar continues to render at the bottom of the screen (verify the existing custom `snackbarHost` rendering still does this after ticket 09's state changes)
- [x] FAB is offset upward above the Snackbar while one is visible, and returns to its normal position once dismissed — standard `Scaffold` FAB/Snackbar coexistence, not manually hidden

## Comments

Verified on-device: swiping a task to delete shows the "Task deleted" Snackbar at the bottom
with the FAB shifted up above it (unchanged position/behavior otherwise); tapping Undo restores
the task and the FAB, Snackbar dismiss. This is `Scaffold`'s default FAB/snackbarHost coexistence
— already correct since ticket 06, nothing to change.

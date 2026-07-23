# 18 — Snackbar/FAB bottom positioning

**What to build:** confirm the Snackbar renders at the bottom (already true), and make the FAB shift upward (not hide) while a Snackbar is showing.

**Blocked by:** 09 — Compose stability: immutable collections

**Status:** ready-for-agent

- [ ] Snackbar continues to render at the bottom of the screen (verify the existing custom `snackbarHost` rendering still does this after ticket 09's state changes)
- [ ] FAB is offset upward above the Snackbar while one is visible, and returns to its normal position once dismissed — standard `Scaffold` FAB/Snackbar coexistence, not manually hidden

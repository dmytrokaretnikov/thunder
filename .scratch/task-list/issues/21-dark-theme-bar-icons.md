# 21 — Fix status/nav bar icon colors in dark theme

**What to build:** In dark mode — whether triggered by the system or forced via the in-app setting — the status bar icons (top) and navigation bar icons (bottom) should be white. Currently they can appear dark against a dark background when the in-app theme override is active.

**Blocked by:** None — can start immediately.

**Status:** ready-for-agent

- [ ] Status bar icons are white when dark theme is active
- [ ] Navigation bar icons are white when dark theme is active
- [ ] Both the system-follow mode and the forced-dark in-app setting work correctly
- [ ] Light theme is unaffected (icons remain dark against the light bar)
- [ ] The fix reacts to theme changes at runtime without requiring an app restart

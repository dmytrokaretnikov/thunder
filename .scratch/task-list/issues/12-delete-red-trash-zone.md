# 12 — Delete swipe background reuses High-priority red

**What to build:** the swipe-to-delete background uses the same fixed red defined for High priority instead of `MaterialTheme.colorScheme.errorContainer`.

**Blocked by:** 10 — Explicit priority colors

**Status:** ready-for-agent

- [ ] `SwipeableTaskRow`'s `backgroundContent` uses the High-priority red constant/accessor from ticket 10
- [ ] Delete icon tint remains legible against the new fixed background in both light and dark mode

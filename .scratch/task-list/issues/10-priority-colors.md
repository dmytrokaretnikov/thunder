# 10 — Explicit priority colors

**What to build:** Low/Medium/High get fixed semantic colors (green/yellow/red) instead of theme-derived `tertiary`/`secondary`/`error`, each with a light-mode and dark-mode shade for contrast, bypassing dynamic color.

**Blocked by:** 09 — Compose stability: immutable collections

**Status:** ready-for-agent

- [ ] `ui/theme/Color.kt` gains 6 constants: light+dark shade for each of low(green)/medium(yellow)/high(red)
- [ ] A theme-aware accessor (e.g. `Priority.color()` composable using `isSystemInDarkTheme()` or reading the current dark-mode state) returns the right shade regardless of dynamic color
- [ ] `PriorityIndicator` uses the new accessor instead of `MaterialTheme.colorScheme.*`
- [ ] `PrioritySelector` (add/edit dialog) updated to match if it also renders priority-colored elements

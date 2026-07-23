# 16 — Settings dialog: dark mode

**What to build:** a settings icon on the left of the toolbar opening a dialog to choose Light / Dark / System theme, persisted across launches.

**Blocked by:** 09 — Compose stability: immutable collections

**Status:** ready-for-agent

- [ ] `ThunderTopAppBar` gains a settings-icon action on the left (title stays centered)
- [ ] Settings dialog: 3-way choice (System default / Light / Dark), persisted via the existing `thunder_prefs` DataStore (new repository alongside `UserTokenRepository`, same DataStore instance)
- [ ] `ThunderTheme`/`MainActivity` reads the persisted preference and applies it (System default falls back to `isSystemInDarkTheme()`)
- [ ] Dynamic color behavior (API 31+) is unchanged — no toggle added for it
- [ ] Unit tests: preference repository read/write/default behavior

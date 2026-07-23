# 14 — Sort modes (creation / priority / completion)

**What to build:** a sort icon + dropdown on the toolbar (creation order / priority / completion status), hidden while search is active. Supersedes ADR-0003's "no sorting" clause via new ADR-0006.

**Blocked by:** 13 — Search by title

**Status:** ready-for-agent

- [ ] `docs/adr/0006-supersede-no-sorting.md` written, explicitly superseding ADR-0003's ordering sentence (replace-all reconciliation itself is unaffected)
- [ ] Toolbar gains a sort icon (right side, next to search) opening a dropdown menu with 3 options: Creation date, Priority, Completion status — current mode checked/highlighted
- [ ] Sort icon is hidden while search mode is active (search field + close button occupy that space instead)
- [ ] Priority sort order: High → Medium → Low. Completion sort order: incomplete → done. Both use creation order as the stable tiebreaker within a tier
- [ ] Sort mode is applied on top of (after) any active search filter
- [ ] Unit tests: ViewModel sort-comparator logic for all 3 modes, including tiebreaker behavior

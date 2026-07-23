# 22 — Replace DueDateField with FilterChip in task form dialog

**What to build:** The due date row in the task creation/editing dialog should look like an oval pill chip rather than a plain text row, matching Material3 chip conventions.

**Blocked by:** None — can start immediately.

**Status:** ready-for-agent

- [ ] When no due date is set, an unselected `FilterChip` labelled "Due date" is shown
- [ ] When a due date is set, a selected `FilterChip` shows the formatted date with a trailing X icon to clear it
- [ ] Tapping the chip (selected or unselected) opens the date picker as before
- [ ] Tapping the X clears the date without opening the picker
- [ ] The chip respects the `enabled` flag (disabled while saving)

# 15 — Due dates with relative formatting

**What to build:** an optional, date-only due date on each task, set via the add/edit dialog, rendered as relative text on the row (Today/Tomorrow/Yesterday/±6 days/absolute date beyond that), red when overdue and not done.

**Blocked by:** 09 — Compose stability: immutable collections

**Status:** ready-for-agent

- [ ] `Task.dueDate: LocalDate?` (or epoch-day `Long?`) added to the domain model
- [ ] Room: nullable `dueDate` column added via a real `Migration` (not destructive) on `TaskEntity`/`ThunderDatabase`
- [ ] `CreateTaskRequest`, `TaskDto`, `TaskDtoMapper`, `TaskEntityMapper`, `FakeTaskApiService` updated to carry the field end-to-end
- [ ] `TaskFormDialog` gains an optional `DatePicker` field (date only, no time), clearable
- [ ] Relative-date formatter: `Today`, `Tomorrow`, `Yesterday`, `In N days` / `N days overdue` for the ±6-day window, else an absolute date (`MMM d`, or `MMM d, yyyy` if not the current year)
- [ ] `TaskRow` renders the relative due-date text; red (High-priority red from ticket 10) and only while `!task.done && dueDate is in the past`
- [ ] Unit tests: relative-date formatter across all boundaries (today, tomorrow, yesterday, ±6 days, ±7+ days, year rollover), and Room migration test if the existing test setup supports it

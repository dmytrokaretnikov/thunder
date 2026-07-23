# 02 — View task list: read path, states, refresh

**What to build:** launching the app shows a real (mock-backed) task list that loads, refreshes when scrolled to the bottom, and visibly hits empty/error states over repeated runs — Room is the source of truth the UI observes.

**Blocked by:** 01 — Project scaffolding & DI/token bootstrap

**Status:** ready-for-agent

- [ ] `Task` domain model and `Priority` (Low/Medium/High) enum are defined
- [ ] Room entity + DAO exist; DAO exposes a `Flow` query for all tasks (plain creation order)
- [ ] Repository exposes `Flow<List<Task>>` backed by the Room DAO
- [ ] Real Retrofit `GET /tasks` service + DTOs exist (placeholder base URL, kotlinx.serialization converter, `Authorization` header carrying the stubbed token), returning `kotlin.Result<T>`
- [ ] Fake API implementation of the same service interface exists: 300–800ms delay, ~15% failure rate, failure source (`Random`/`FailureSource`) is constructor-injected; bound in Koin in place of the real service
- [ ] Repository reconciles a successful `GET /tasks` response into Room via replace-all in a single transaction
- [ ] ViewModel exposes UI state covering Loading, Empty (no tasks), Content, and Error
- [ ] Stale-while-error: if Room already has cached tasks, a failed refresh keeps them visible with a transient error surfaced (banner/Snackbar) instead of blanking the screen; full-screen error state only fires when there's no cached data at all
- [ ] `GET /tasks` fires once on app start
- [ ] Scrolling the list to the bottom triggers another full `GET /tasks` fetch (not pagination)
- [ ] List screen renders each task's title, a priority indicator, and a completion switch (switch reflects `done` but is not yet interactive — wiring lands in ticket 04)
- [ ] Unit tests: repository reconciliation (replace-all) and both stale-while-error and no-cache-error ViewModel state transitions; fake API delay + deterministic failure injection (forced success/failure via the injected source)

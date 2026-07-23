# Multi-module, package-based clean architecture

Thunder is structured as three Gradle modules:

- **`:app`** — thin shell containing only `MainActivity` and `ThunderApplication` (Koin initialisation).
- **`:core`** — shared infrastructure: theme, DataStore token/preferences, shared UI components (top app bar, settings dialog).
- **`:feature:tasklist`** — everything for the task list feature: Room database, Retrofit network layer, repository, domain model, and Compose presentation.

Package structure within each module mirrors the clean-architecture layers (`data`, `domain`, `presentation`). This split was introduced in tickets 24-26 once the codebase grew large enough that a logical boundary between shared infrastructure and feature code became worthwhile. If a second feature is added, it gets its own `:feature:<name>` module following the same pattern.

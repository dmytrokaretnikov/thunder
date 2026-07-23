# Single-module, package-based clean architecture

Thunder has exactly one feature (the task list) today. "Clean architecture, feature-based modules" is implemented as package structure within a single `:app` Gradle module (`com.dakar.thunder.feature.tasklist.*`, `.core.data`, `.core.network`, etc.), not as separate Gradle subprojects. Real module boundaries pay off when independent build/test cycles are needed across multiple features; for one feature, splitting now would be pure ceremony. Revisit if/when a second feature is added.

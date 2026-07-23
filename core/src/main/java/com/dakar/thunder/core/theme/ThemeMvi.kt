package com.dakar.thunder.core.theme

import com.dakar.thunder.core.mvi.UiIntent
import com.dakar.thunder.core.mvi.UiState

/** UI state for the app theme. */
data class ThemeState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
) : UiState

/** Intents for the app theme ViewModel. */
sealed interface ThemeIntent : UiIntent {
    data class SetThemeMode(
        val mode: ThemeMode,
    ) : ThemeIntent
}

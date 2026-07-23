package com.dakar.thunder.core.theme

import androidx.lifecycle.viewModelScope
import com.dakar.thunder.core.mvi.MviViewModel
import com.dakar.thunder.core.mvi.UiEffect
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Theme ViewModel has no side effects — this sealed interface has no implementations. */
sealed interface ThemeEffect : UiEffect

class AppThemeViewModel(
    private val repository: ThemePreferenceRepository,
) : MviViewModel<ThemeState, ThemeIntent, ThemeEffect>() {
    override val state: StateFlow<ThemeState> =
        repository
            .observeThemeMode()
            .map { ThemeState(themeMode = it) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeState())

    override fun onIntent(intent: ThemeIntent) {
        when (intent) {
            is ThemeIntent.SetThemeMode ->
                viewModelScope.launch {
                    repository.setThemeMode(intent.mode)
                }
        }
    }
}

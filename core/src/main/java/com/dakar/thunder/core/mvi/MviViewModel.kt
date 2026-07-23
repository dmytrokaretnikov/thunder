package com.dakar.thunder.core.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Marker interface for a screen's UI state. */
interface UiState

/** Marker interface for user intents / UI actions. */
interface UiIntent

/** Marker interface for one-shot side effects (navigation, snackbars, etc.). */
interface UiEffect

/**
 * Base ViewModel for MVI (Model–View–Intent) architecture.
 *
 * Contracts:
 *  - [state] — single source of truth for the UI; collected as a [StateFlow].
 *  - [onIntent] — the only entry point for all user actions.
 *  - [effects] — one-shot side effects delivered exactly once, never replayed on resubscription.
 *
 * Subclass responsibilities:
 *  1. Declare [state] (typically as a [kotlinx.coroutines.flow.stateIn]-backed [StateFlow]).
 *  2. Implement [onIntent] to route intents to private handler functions.
 *  3. Call [sendEffect] when a one-shot effect (e.g. Snackbar) needs to reach the UI.
 */
abstract class MviViewModel<S : UiState, I : UiIntent, E : UiEffect> : ViewModel() {
    /** Single source of truth for the UI. Subclasses define how it is built. */
    abstract val state: StateFlow<S>

    private val _effects = Channel<E>(Channel.BUFFERED)

    /**
     * One-shot side effects consumed by the UI exactly once.
     * Unlike [state], these are never replayed to late collectors.
     */
    val effects: Flow<E> = _effects.receiveAsFlow()

    /** Route an [intent] (user action) to the appropriate handler. */
    abstract fun onIntent(intent: I)

    /** Enqueue a [effect] to be delivered to the UI exactly once. */
    protected fun sendEffect(effect: E) {
        viewModelScope.launch { _effects.send(effect) }
    }
}

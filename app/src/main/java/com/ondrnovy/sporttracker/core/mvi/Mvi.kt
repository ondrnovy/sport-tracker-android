package com.ondrnovy.sporttracker.core.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Immutable snapshot a screen renders from. */
interface UiState

/** A user intent / action flowing into a [MviViewModel]. */
interface UiEvent

/** A one-off side effect (navigation, snackbar) the screen consumes exactly once. */
interface UiEffect

/**
 * Minimal MVI foundation shared by every screen:
 *
 *  - a single observable [state] (the model),
 *  - an [onEvent] funnel for intents,
 *  - a one-shot [effect] stream for navigation/snackbars.
 *
 * Keeping it tiny on purpose – it gives a uniform, predictable shape across the project
 * without dragging in a heavier framework.
 */
abstract class MviViewModel<S : UiState, E : UiEvent, F : UiEffect>(
    initialState: S,
) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    private val events = MutableSharedFlow<E>(extraBufferCapacity = 16)

    private val _effect = Channel<F>(Channel.BUFFERED)
    val effect: Flow<F> = _effect.receiveAsFlow()

    protected val currentState: S get() = _state.value

    init {
        viewModelScope.launch {
            events.collect { handleEvent(it) }
        }
    }

    /** Entry point for the UI to push an intent. */
    fun onEvent(event: E) {
        events.tryEmit(event)
    }

    protected abstract suspend fun handleEvent(event: E)

    protected fun setState(reducer: S.() -> S) {
        _state.update(reducer)
    }

    protected fun sendEffect(effect: F) {
        viewModelScope.launch { _effect.send(effect) }
    }
}

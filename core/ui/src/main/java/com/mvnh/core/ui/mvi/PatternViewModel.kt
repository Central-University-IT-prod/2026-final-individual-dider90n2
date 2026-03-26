package com.mvnh.core.ui.mvi

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Base MVI ViewModel that provides a unidirectional data-flow skeleton.
 *
 * Subclasses implement [onIntent] to react to user actions, call [reduce]
 * to update [state], and call [sendEffect] to emit one-shot side effects
 * (navigation, snackbars, etc.) consumed by the UI.
 *
 * @param State   immutable UI state data class.
 * @param Intent  sealed hierarchy of user actions.
 * @param Effect  sealed hierarchy of one-shot side effects.
 */
@Stable
abstract class PatternViewModel<State, Intent, Effect>(
    initialState: State
) : ViewModel(), ViewModelContext<State, Effect> {
    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<State> get() = _state.asStateFlow()

    override val scope: CoroutineScope get() = viewModelScope

    private val _effect = Channel<Effect>()
    val effect: Channel<Effect> get() = _effect

    fun processIntent(intent: Intent) {
        viewModelScope.launch {
            onIntent(intent)
        }
    }

    protected abstract suspend fun onIntent(intent: Intent)

    override fun reduce(update: State.() -> State) {
        _state.value = _state.value.update()
    }

    override fun sendEffect(effect: Effect) {
        _effect.trySend(effect)
    }

    protected fun attachDelegates(vararg delegates: ViewModelDelegate<State, Effect>) {
        delegates.forEach { it.attach(this) }
    }
}
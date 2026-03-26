package com.mvnh.core.ui.mvi

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow

/**
 * Context that provides delegates access to ViewModel capabilities:
 * state reading, state reduction, effect sending, and coroutine scope.
 */
interface ViewModelContext<State, Effect> {
    val state: StateFlow<State>
    val scope: CoroutineScope
    fun reduce(update: State.() -> State)
    fun sendEffect(effect: Effect)
}

/**
 * Base class for ViewModel delegates that handle a specific domain of logic.
 * Delegates are created via Hilt injection and attached to the ViewModel in `init`.
 */
abstract class ViewModelDelegate<State, Effect> {

    private var _context: ViewModelContext<State, Effect>? = null

    protected val context: ViewModelContext<State, Effect>
        get() = _context ?: error("Delegate not attached. Call attach(context) first.")

    fun attach(context: ViewModelContext<State, Effect>) {
        _context = context
    }

    protected val currentState: State
        get() = context.state.value

    protected fun reduce(update: State.() -> State) {
        context.reduce(update)
    }

    protected fun sendEffect(effect: Effect) {
        context.sendEffect(effect)
    }

    protected val scope: CoroutineScope
        get() = context.scope
}

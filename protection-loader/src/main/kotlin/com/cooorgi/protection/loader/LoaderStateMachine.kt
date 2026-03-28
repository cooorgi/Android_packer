package com.cooorgi.protection.loader

/**
 * T26 — Shell loader lifecycle state machine.
 *
 * States:
 *   INIT → ATTACH_PRELOAD → CREATE_CORE → [LAZY_FEATURE] → READY
 *                                       ↘ DEGRADED
 *                                       ↘ FAILED
 *
 * Transitions are one-way; going backwards is an error.
 */
class LoaderStateMachine {
    enum class State {
        INIT, ATTACH_PRELOAD, CREATE_CORE, LAZY_FEATURE, READY, DEGRADED, FAILED
    }

    enum class Event {
        ATTACH_START, ATTACH_SUCCESS, ATTACH_FAIL,
        CREATE_START, CREATE_SUCCESS, CREATE_FAIL,
        LAZY_START, LAZY_SUCCESS, LAZY_FAIL,
        DEGRADE
    }

    @Volatile var state: State = State.INIT
        private set

    private val listeners = mutableListOf<(State, State) -> Unit>()

    fun addListener(l: (from: State, to: State) -> Unit) { listeners += l }

    fun transition(event: Event): State {
        val next = resolve(state, event)
        if (next != state) {
            val prev = state
            state = next
            listeners.forEach { it(prev, next) }
        }
        return state
    }

    private fun resolve(current: State, event: Event): State = when (current to event) {
        State.INIT           to Event.ATTACH_START   -> State.ATTACH_PRELOAD
        State.ATTACH_PRELOAD to Event.ATTACH_SUCCESS -> State.CREATE_CORE
        State.ATTACH_PRELOAD to Event.ATTACH_FAIL    -> State.FAILED
        State.ATTACH_PRELOAD to Event.DEGRADE        -> State.DEGRADED
        State.CREATE_CORE    to Event.CREATE_SUCCESS -> State.READY
        State.CREATE_CORE    to Event.CREATE_FAIL    -> State.FAILED
        State.CREATE_CORE    to Event.DEGRADE        -> State.DEGRADED
        State.CREATE_CORE    to Event.LAZY_START     -> State.LAZY_FEATURE
        State.LAZY_FEATURE   to Event.LAZY_SUCCESS   -> State.READY
        State.LAZY_FEATURE   to Event.LAZY_FAIL      -> State.DEGRADED
        else -> current  // no-op for undefined transitions
    }

    val isTerminal: Boolean get() = state == State.READY || state == State.FAILED
    val isUsable:   Boolean get() = state == State.READY || state == State.DEGRADED
}

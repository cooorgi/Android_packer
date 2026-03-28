package com.cooorgi.protection.loader

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class LoaderStateMachineTest {
    @Test fun `initial state is INIT`() {
        assertEquals(LoaderStateMachine.State.INIT, LoaderStateMachine().state)
    }

    @Test fun `happy path reaches READY`() {
        val sm = LoaderStateMachine()
        sm.transition(LoaderStateMachine.Event.ATTACH_START)
        sm.transition(LoaderStateMachine.Event.ATTACH_SUCCESS)
        sm.transition(LoaderStateMachine.Event.CREATE_SUCCESS)
        assertEquals(LoaderStateMachine.State.READY, sm.state)
        assertTrue(sm.isUsable)
    }

    @Test fun `attach failure goes to FAILED`() {
        val sm = LoaderStateMachine()
        sm.transition(LoaderStateMachine.Event.ATTACH_START)
        sm.transition(LoaderStateMachine.Event.ATTACH_FAIL)
        assertEquals(LoaderStateMachine.State.FAILED, sm.state)
        assertFalse(sm.isUsable)
    }

    @Test fun `create failure goes to FAILED`() {
        val sm = LoaderStateMachine()
        sm.transition(LoaderStateMachine.Event.ATTACH_START)
        sm.transition(LoaderStateMachine.Event.ATTACH_SUCCESS)
        sm.transition(LoaderStateMachine.Event.CREATE_FAIL)
        assertEquals(LoaderStateMachine.State.FAILED, sm.state)
    }

    @Test fun `degrade event from CREATE_CORE goes to DEGRADED`() {
        val sm = LoaderStateMachine()
        sm.transition(LoaderStateMachine.Event.ATTACH_START)
        sm.transition(LoaderStateMachine.Event.ATTACH_SUCCESS)
        sm.transition(LoaderStateMachine.Event.DEGRADE)
        assertEquals(LoaderStateMachine.State.DEGRADED, sm.state)
        assertTrue(sm.isUsable)
    }

    @Test fun `listener is notified on transition`() {
        val events = mutableListOf<Pair<LoaderStateMachine.State, LoaderStateMachine.State>>()
        val sm = LoaderStateMachine()
        sm.addListener { from, to -> events += from to to }
        sm.transition(LoaderStateMachine.Event.ATTACH_START)
        assertEquals(1, events.size)
        assertEquals(LoaderStateMachine.State.INIT, events[0].first)
        assertEquals(LoaderStateMachine.State.ATTACH_PRELOAD, events[0].second)
    }

    @Test fun `undefined transition is a no-op`() {
        val sm = LoaderStateMachine()
        val s = sm.transition(LoaderStateMachine.Event.LAZY_SUCCESS) // undefined at INIT
        assertEquals(LoaderStateMachine.State.INIT, s)
    }
}

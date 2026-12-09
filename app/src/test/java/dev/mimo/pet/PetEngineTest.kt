package dev.mimo.pet

import dev.mimo.pet.model.*
import org.junit.Assert.*
import org.junit.Test

class PetEngineTest {
    @Test fun tapAndTimeoutReturnToIdle() {
        val machine=PetStateMachine(); machine.transition(PetStateMachine.Event.TAP)
        assertEquals(PetState.HAPPY,machine.state); machine.transition(PetStateMachine.Event.TIMEOUT)
        assertEquals(PetState.IDLE,machine.state)
    }
    @Test fun dragAndPauseTransitionsAreExplicit() {
        val machine=PetStateMachine(); machine.transition(PetStateMachine.Event.DRAG_START)
        assertEquals(PetState.DRAGGING,machine.state); machine.transition(PetStateMachine.Event.PAUSE)
        assertEquals(PetState.PAUSED,machine.state)
    }
    @Test fun themeIsIndependentAndDeclaresExpressions() {
        assertEquals("DEFAULT_SQUARE",DefaultSquareTheme.id)
        assertTrue(DefaultSquareTheme.supportedStates.containsAll(listOf(PetState.HAPPY,PetState.SLEEPY,PetState.CURIOUS)))
    }
    @Test fun positionIsClampedToVisibleBounds() {
        assertEquals(20 to 40,clampPosition(500,-2,100,100,80))
    }
}

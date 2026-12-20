package inc.`fun`.joyride.art

import org.junit.Assert.*
import org.junit.Test

class WishClockTest {
    @Test fun rubbingFillsTheLampAndCallsTheGenieOnce() {
        val clock = WishClock(100f)
        assertFalse(clock.rub(60f))
        assertEquals(.6f, clock.charge, .001f)
        assertFalse(clock.rub(0f))
        assertFalse(clock.opened)
        assertTrue(clock.rub(40f))
        assertTrue(clock.opened)
        assertFalse(clock.rub(500f))
    }

    @Test fun timeOnlyRunsAfterTheGenieIsCalledAndStopsAtTheEnd() {
        val clock = WishClock(100f)
        clock.advance(1000f)
        clock.skip()
        assertFalse(clock.opened)
        clock.open()
        repeat(200) { clock.advance(64f) }
        assertTrue(clock.finished)
        val end = clock.ms
        clock.advance(64f)
        assertEquals(end, clock.ms, 0f)
    }

    @Test fun skippingVisitsEachLineInOrder() {
        val clock = WishClock(100f).apply { open() }
        for (cue in listOf(WishClock.HI, WishClock.DESCRIPTION, WishClock.BUTTON, WishClock.BUTTON)) {
            clock.skip()
            assertEquals(cue, clock.ms, 0f)
        }
    }

    @Test fun theEntranceStartsHiddenOvershootsAndSettles() {
        assertEquals(0f, WishClock.spring(0f, 1f, 0f), .001f)
        assertEquals(1f, WishClock.spring(0f, 1f, 1f), .001f)
        assertTrue((1..9).any { WishClock.spring(0f, 1f, it / 10f) > 1.02f })
    }
}

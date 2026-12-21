package app.zaki.pet.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedMouthAnimationTest {

    @Test
    fun mouthOpensDuringFoodFlightAndClosesAfterChewing() {
        assertEquals(0.12f, feedMouthOpen(0f), TOLERANCE)
        assertEquals(0.98f, feedMouthOpen(0.42f), TOLERANCE)
        assertEquals(0.98f, feedMouthOpen(0.55f), TOLERANCE)
        assertEquals(0f, feedMouthOpen(1f), TOLERANCE)
        assertEquals(0f, feedMouthOpen(1.5f), TOLERANCE)
        assertEquals(0.12f, feedMouthOpen(-0.5f), TOLERANCE)
    }

    @Test
    fun mouthOpeningStaysWithinValidRangeForWholeEffect() {
        var previous = feedMouthOpen(0f)
        assertTrue(previous in 0f..1f)
        for (step in 1..100) {
            val current = feedMouthOpen(step / 100f)
            assertTrue("step $step -> $current", current in 0f..1f)
            if (step <= 40) {
                assertTrue("mouth should open during flight at step $step", current >= previous)
            }
            previous = current
        }
    }

    private companion object {
        const val TOLERANCE = 0.0001f
    }
}

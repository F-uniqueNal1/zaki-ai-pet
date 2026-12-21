package app.zaki.pet.feature.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoomInteractablesTest {

    private val bubbles = listOf(
        RoomTap(0.28f, 0.24f),
        RoomTap(0.68f, 0.18f),
        RoomTap(0.46f, 0.46f),
        RoomTap(0.80f, 0.52f),
        RoomTap(0.22f, 0.68f)
    )

    @Test
    fun tapOnBubbleSelectsThatBubble() {
        assertEquals(0, nearestBubbleIndex(RoomTap(0.28f, 0.24f), bubbles))
        assertEquals(2, nearestBubbleIndex(RoomTap(0.47f, 0.45f), bubbles))
        assertEquals(4, nearestBubbleIndex(RoomTap(0.22f, 0.68f), bubbles))
    }

    @Test
    fun tapBetweenBubblesSelectsNearestWithinHitRadius() {
        assertEquals(1, nearestBubbleIndex(RoomTap(0.72f, 0.20f), bubbles))
        assertEquals(3, nearestBubbleIndex(RoomTap(0.83f, 0.50f), bubbles))
    }

    @Test
    fun tapOutsideEveryBubbleReturnsNull() {
        assertNull(nearestBubbleIndex(RoomTap(0.50f, 0.95f), bubbles))
        assertNull(nearestBubbleIndex(RoomTap(0.50f, 0.50f), emptyList()))
    }

    @Test
    fun onlyActiveBubblesParticipateInNearestLookup() {
        val active = listOf(bubbles[0], bubbles[4])
        assertEquals(0, nearestBubbleIndex(RoomTap(0.30f, 0.25f), active))
        assertEquals(1, nearestBubbleIndex(RoomTap(0.24f, 0.66f), active))
        assertNull(nearestBubbleIndex(RoomTap(0.68f, 0.18f), active))
    }
}

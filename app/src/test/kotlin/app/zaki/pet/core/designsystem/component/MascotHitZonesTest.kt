package app.zaki.pet.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Test

class MascotHitZonesTest {

    @Test
    fun earsOccupyOuterTopBandWhileHeadCenterStaysHead() {
        assertEquals(ZakiMascotZone.EARS, mascotZoneAt(0.10f, 0.10f))
        assertEquals(ZakiMascotZone.EARS, mascotZoneAt(0.95f, 0.35f))
        assertEquals(ZakiMascotZone.HEAD, mascotZoneAt(0.50f, 0.20f))
        assertEquals(ZakiMascotZone.HEAD, mascotZoneAt(0.50f, 0.55f))
    }

    @Test
    fun bellyAndFeetBandsSplitLowerBody() {
        assertEquals(ZakiMascotZone.BELLY, mascotZoneAt(0.50f, 0.56f))
        assertEquals(ZakiMascotZone.BELLY, mascotZoneAt(0.50f, 0.80f))
        assertEquals(ZakiMascotZone.FEET, mascotZoneAt(0.50f, 0.81f))
        assertEquals(ZakiMascotZone.FEET, mascotZoneAt(0.50f, 1.40f))
    }

    @Test
    fun outOfRangeCoordinatesClampIntoValidZones() {
        assertEquals(ZakiMascotZone.EARS, mascotZoneAt(-0.5f, -1f))
        assertEquals(ZakiMascotZone.FEET, mascotZoneAt(2f, 2f))
    }

    @Test
    fun tapZonesTriggerDistinctInteractions() {
        assertEquals(ZakiMascotInteraction.EAR_TAP, resolveMascotTapInteraction(ZakiMascotZone.EARS, false))
        assertEquals(ZakiMascotInteraction.HEAD_TAP, resolveMascotTapInteraction(ZakiMascotZone.HEAD, false))
        assertEquals(ZakiMascotInteraction.BELLY_RUB, resolveMascotTapInteraction(ZakiMascotZone.BELLY, false))
        assertEquals(ZakiMascotInteraction.FOOT_TAP, resolveMascotTapInteraction(ZakiMascotZone.FEET, false))
    }

    @Test
    fun longPressPetsAnyZone() {
        ZakiMascotZone.entries.forEach { zone ->
            assertEquals(ZakiMascotInteraction.PET, resolveMascotTapInteraction(zone, heldLong = true))
        }
    }

    @Test
    fun draggingAnyZoneSwingsTheMascot() {
        ZakiMascotZone.entries.forEach { zone ->
            assertEquals(ZakiMascotInteraction.SWING, resolveMascotDragInteraction(zone))
        }
    }
}

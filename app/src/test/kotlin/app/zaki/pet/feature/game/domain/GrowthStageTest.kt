package app.zaki.pet.feature.game.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GrowthStageTest {

    @Test
    fun xpThresholdsMapToStages() {
        assertEquals(GrowthStage.BABY, GrowthStage.forXp(-50))
        assertEquals(GrowthStage.BABY, GrowthStage.forXp(0))
        assertEquals(GrowthStage.BABY, GrowthStage.forXp(119))
        assertEquals(GrowthStage.KID, GrowthStage.forXp(120))
        assertEquals(GrowthStage.KID, GrowthStage.forXp(349))
        assertEquals(GrowthStage.TEEN, GrowthStage.forXp(350))
        assertEquals(GrowthStage.TEEN, GrowthStage.forXp(799))
        assertEquals(GrowthStage.ADULT, GrowthStage.forXp(800))
        assertEquals(GrowthStage.ADULT, GrowthStage.forXp(5_000))
    }

    @Test
    fun stageOrderingAndNextStage() {
        assertTrue(GrowthStage.ADULT.isAtLeast(GrowthStage.KID))
        assertTrue(GrowthStage.KID.isAtLeast(GrowthStage.KID))
        assertFalse(GrowthStage.BABY.isAtLeast(GrowthStage.KID))
        assertEquals(GrowthStage.KID, GrowthStage.BABY.next)
        assertEquals(GrowthStage.TEEN, GrowthStage.KID.next)
        assertEquals(GrowthStage.ADULT, GrowthStage.TEEN.next)
        assertNull(GrowthStage.ADULT.next)
        assertTrue(GrowthStage.ADULT.isMaxStage)
        assertFalse(GrowthStage.BABY.isMaxStage)
    }

    @Test
    fun progressWithinStageClampsToBounds() {
        assertProgress(0.0, GrowthStage.BABY.progressWithinStage(0))
        assertProgress(0.5, GrowthStage.BABY.progressWithinStage(60))
        assertProgress(1.0, GrowthStage.BABY.progressWithinStage(120))
        assertProgress(0.0, GrowthStage.BABY.progressWithinStage(-10))
        assertProgress(0.0, GrowthStage.KID.progressWithinStage(120))
        assertProgress(0.5, GrowthStage.KID.progressWithinStage(235))
        assertProgress(1.0, GrowthStage.KID.progressWithinStage(999))
        assertProgress(1.0, GrowthStage.ADULT.progressWithinStage(800))
        assertProgress(1.0, GrowthStage.ADULT.progressWithinStage(2_000))
    }

    @Test
    fun xpRemainingInStage() {
        assertEquals(120, GrowthStage.BABY.xpRemainingInStage(0))
        assertEquals(60, GrowthStage.BABY.xpRemainingInStage(60))
        assertEquals(230, GrowthStage.KID.xpRemainingInStage(120))
        assertEquals(150, GrowthStage.TEEN.xpRemainingInStage(650))
        assertNull(GrowthStage.ADULT.xpRemainingInStage(800))
    }

    private fun assertProgress(expected: Double, actual: Float) {
        assertEquals(expected, actual.toDouble(), 0.0001)
    }
}

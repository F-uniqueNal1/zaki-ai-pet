package app.zaki.pet.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CompanionGrowthTest {

    @Test
    fun everyMascotStageMapsToMatchingCompanionGrowth() {
        assertEquals(CompanionGrowth.BABY, ZakiMascotStage.BABY.toCompanionGrowth())
        assertEquals(CompanionGrowth.KID, ZakiMascotStage.KID.toCompanionGrowth())
        assertEquals(CompanionGrowth.TEEN, ZakiMascotStage.TEEN.toCompanionGrowth())
        assertEquals(CompanionGrowth.ADULT, ZakiMascotStage.ADULT.toCompanionGrowth())
    }

    @Test
    fun companionGrowsLargerWithEveryStage() {
        val sizes = listOf(
            ZakiMascotStage.BABY,
            ZakiMascotStage.KID,
            ZakiMascotStage.TEEN,
            ZakiMascotStage.ADULT
        ).map { stage -> companionSizeFraction(stage) }

        assertEquals(listOf(0.72f, 0.82f, 0.92f, 1f), sizes)
        sizes.zipWithNext().forEach { (smaller, larger) ->
            assertTrue(larger > smaller)
        }
    }
}

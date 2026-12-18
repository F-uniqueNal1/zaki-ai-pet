package app.zaki.pet.feature.game.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PetRulesTest {

    @Test
    fun projectionDecaysNeedsByElapsedHours() {
        val pet = pet(hunger = 80, happiness = 80, energy = 80, lastUpdatedAtMillis = NOW)
        val projected = PetRules.projectNeeds(pet, NOW + HOUR * 2)
        assertEquals(60, projected.hunger)
        assertEquals(68, projected.happiness)
        assertEquals(64, projected.energy)
        assertEquals(NOW + HOUR * 2, projected.lastUpdatedAtMillis)
    }

    @Test
    fun projectionCapsOfflineDecayAtOneDayAndNeverGoesNegative() {
        val pet = pet(hunger = 80, happiness = 80, energy = 80, lastUpdatedAtMillis = NOW)
        val projected = PetRules.projectNeeds(pet, NOW + HOUR * 72)
        assertEquals(0, projected.hunger)
        assertEquals(0, projected.happiness)
        assertEquals(0, projected.energy)
        assertEquals(NOW + HOUR * 72, projected.lastUpdatedAtMillis)
    }

    @Test
    fun projectionIgnoresClockGoingBackwards() {
        val pet = pet(hunger = 60, happiness = 60, energy = 60, lastUpdatedAtMillis = NOW)
        val projected = PetRules.projectNeeds(pet, NOW - HOUR)
        assertEquals(pet, projected)
    }

    @Test
    fun feedingAddsNeedsAndXp() {
        val pet = pet(hunger = 40, happiness = 50, xp = 10)
        val food = requireNotNull(ShopCatalog.foodById(ShopCatalog.FOOD_BERRIES_ID))
        val outcome = PetRules.feed(pet, food, NOW)
        assertTrue(outcome is CareOutcome.Applied)
        val applied = outcome as CareOutcome.Applied
        assertEquals(CareAction.FEED, applied.action)
        assertEquals(ShopCatalog.FOOD_BERRIES_ID, applied.foodId)
        assertEquals(68, applied.pet.hunger)
        assertEquals(56, applied.pet.happiness)
        assertEquals(16, applied.pet.xp)
        assertEquals(6, applied.xpGained)
        assertFalse(applied.grewUp)
    }

    @Test
    fun feedingProjectsNeedsBeforeApplyingFood() {
        val pet = pet(hunger = 40, happiness = 50, energy = 50, xp = 0, lastUpdatedAtMillis = NOW)
        val food = requireNotNull(ShopCatalog.foodById(ShopCatalog.FOOD_BERRIES_ID))
        val outcome = PetRules.feed(pet, food, NOW + HOUR) as CareOutcome.Applied
        assertEquals(58, outcome.pet.hunger)
        assertEquals(50, outcome.pet.happiness)
        assertEquals(42, outcome.pet.energy)
        assertEquals(NOW + HOUR, outcome.pet.lastUpdatedAtMillis)
    }

    @Test
    fun feedingBlocksWhenTooFull() {
        val pet = pet(hunger = 96)
        val food = requireNotNull(ShopCatalog.foodById(ShopCatalog.FOOD_BERRIES_ID))
        assertEquals(
            CareOutcome.Blocked(action = CareAction.FEED, reason = CareBlockReason.TOO_FULL),
            PetRules.feed(pet, food, NOW)
        )
    }

    @Test
    fun feedingCapsNeedsAtMaximumAndCanTriggerGrowth() {
        val pet = pet(hunger = 90, happiness = 98, xp = 115)
        val food = requireNotNull(ShopCatalog.foodById(ShopCatalog.FOOD_BERRIES_ID))
        val outcome = PetRules.feed(pet, food, NOW) as CareOutcome.Applied
        assertEquals(100, outcome.pet.hunger)
        assertEquals(100, outcome.pet.happiness)
        assertEquals(121, outcome.pet.xp)
        assertEquals(GrowthStage.BABY, outcome.stageBefore)
        assertEquals(GrowthStage.KID, outcome.stageAfter)
        assertTrue(outcome.grewUp)
    }

    @Test
    fun playingRequiresEnergyAndRoomForHappiness() {
        assertEquals(
            CareOutcome.Blocked(action = CareAction.PLAY, reason = CareBlockReason.TOO_TIRED),
            PetRules.play(pet(energy = 9), NOW)
        )
        assertEquals(
            CareOutcome.Blocked(action = CareAction.PLAY, reason = CareBlockReason.ALREADY_HAPPY),
            PetRules.play(pet(happiness = 100, energy = 50), NOW)
        )
    }

    @Test
    fun playingCostsEnergyAndHungerAndAddsHappinessAndXp() {
        val outcome = PetRules.play(pet(hunger = 20, happiness = 50, energy = 20, xp = 4), NOW)
        val applied = outcome as CareOutcome.Applied
        assertEquals(CareAction.PLAY, applied.action)
        assertEquals(78, applied.pet.happiness)
        assertEquals(10, applied.pet.energy)
        assertEquals(16, applied.pet.hunger)
        assertEquals(12, applied.pet.xp)
        assertEquals(8, applied.xpGained)
    }

    @Test
    fun restingBlocksWhenFullOfEnergy() {
        assertEquals(
            CareOutcome.Blocked(action = CareAction.REST, reason = CareBlockReason.FULL_OF_ENERGY),
            PetRules.rest(pet(energy = 96), NOW)
        )
    }

    @Test
    fun restingRestoresEnergyAndAddsXp() {
        val applied = PetRules.rest(pet(happiness = 96, energy = 40, xp = 0), NOW) as CareOutcome.Applied
        assertEquals(CareAction.REST, applied.action)
        assertEquals(78, applied.pet.energy)
        assertEquals(98, applied.pet.happiness)
        assertEquals(5, applied.pet.xp)
        assertEquals(5, applied.xpGained)
    }

    private fun pet(
        xp: Int = 0,
        hunger: Int = 50,
        happiness: Int = 50,
        energy: Int = 50,
        lastUpdatedAtMillis: Long = NOW
    ): Pet = Pet(
        xp = xp,
        hunger = hunger,
        happiness = happiness,
        energy = energy,
        activeOutfitId = null,
        activeRoomThemeId = ShopCatalog.DEFAULT_ROOM_ID,
        lastUpdatedAtMillis = lastUpdatedAtMillis
    )

    private companion object {
        const val NOW = 10_000_000L
        const val HOUR = 3_600_000L
    }
}

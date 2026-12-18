package app.zaki.pet.feature.game.domain

import kotlin.math.roundToInt

object PetRules {
    private const val MILLIS_PER_HOUR = 3_600_000.0
    private const val HUNGER_DECAY_PER_HOUR = 10.0
    private const val HAPPINESS_DECAY_PER_HOUR = 6.0
    private const val ENERGY_DECAY_PER_HOUR = 8.0
    private const val MAX_OFFLINE_DECAY_HOURS = 24.0

    private const val CARE_BLOCK_THRESHOLD = 96
    private const val PLAY_MIN_ENERGY = 10
    private const val PLAY_HAPPINESS_GAIN = 28
    private const val PLAY_ENERGY_COST = 10
    private const val PLAY_HUNGER_COST = 4
    private const val PLAY_XP_GAIN = 8
    private const val REST_ENERGY_GAIN = 38
    private const val REST_HAPPINESS_GAIN = 2
    private const val REST_XP_GAIN = 5

    fun projectNeeds(pet: Pet, nowMillis: Long): Pet {
        val elapsedMillis = (nowMillis - pet.lastUpdatedAtMillis).coerceAtLeast(0L)
        if (elapsedMillis == 0L) return pet
        val elapsedHours = (elapsedMillis / MILLIS_PER_HOUR).coerceAtMost(MAX_OFFLINE_DECAY_HOURS)
        return pet.copy(
            hunger = decay(pet.hunger, HUNGER_DECAY_PER_HOUR * elapsedHours),
            happiness = decay(pet.happiness, HAPPINESS_DECAY_PER_HOUR * elapsedHours),
            energy = decay(pet.energy, ENERGY_DECAY_PER_HOUR * elapsedHours),
            lastUpdatedAtMillis = nowMillis
        )
    }

    fun feed(pet: Pet, food: FoodItem, nowMillis: Long): CareOutcome {
        val current = projectNeeds(pet, nowMillis)
        if (current.hunger >= CARE_BLOCK_THRESHOLD) {
            return CareOutcome.Blocked(action = CareAction.FEED, reason = CareBlockReason.TOO_FULL)
        }
        val updated = current.copy(
            hunger = (current.hunger + food.hungerRestore).coerceAtMost(Pet.MAX_NEED),
            happiness = (current.happiness + food.happinessBoost).coerceAtMost(Pet.MAX_NEED),
            xp = current.xp + food.xpGain,
            lastUpdatedAtMillis = nowMillis
        )
        return applied(CareAction.FEED, current, updated, food.xpGain, foodId = food.id)
    }

    fun play(pet: Pet, nowMillis: Long): CareOutcome {
        val current = projectNeeds(pet, nowMillis)
        return when {
            current.energy < PLAY_MIN_ENERGY -> CareOutcome.Blocked(
                action = CareAction.PLAY,
                reason = CareBlockReason.TOO_TIRED
            )
            current.happiness >= Pet.MAX_NEED -> CareOutcome.Blocked(
                action = CareAction.PLAY,
                reason = CareBlockReason.ALREADY_HAPPY
            )
            else -> {
                val updated = current.copy(
                    happiness = (current.happiness + PLAY_HAPPINESS_GAIN).coerceAtMost(Pet.MAX_NEED),
                    energy = (current.energy - PLAY_ENERGY_COST).coerceAtLeast(Pet.MIN_NEED),
                    hunger = (current.hunger - PLAY_HUNGER_COST).coerceAtLeast(Pet.MIN_NEED),
                    xp = current.xp + PLAY_XP_GAIN,
                    lastUpdatedAtMillis = nowMillis
                )
                applied(CareAction.PLAY, current, updated, PLAY_XP_GAIN)
            }
        }
    }

    fun rest(pet: Pet, nowMillis: Long): CareOutcome {
        val current = projectNeeds(pet, nowMillis)
        if (current.energy >= CARE_BLOCK_THRESHOLD) {
            return CareOutcome.Blocked(action = CareAction.REST, reason = CareBlockReason.FULL_OF_ENERGY)
        }
        val updated = current.copy(
            energy = (current.energy + REST_ENERGY_GAIN).coerceAtMost(Pet.MAX_NEED),
            happiness = (current.happiness + REST_HAPPINESS_GAIN).coerceAtMost(Pet.MAX_NEED),
            xp = current.xp + REST_XP_GAIN,
            lastUpdatedAtMillis = nowMillis
        )
        return applied(CareAction.REST, current, updated, REST_XP_GAIN)
    }

    private fun applied(
        action: CareAction,
        before: Pet,
        after: Pet,
        xpGained: Int,
        foodId: String? = null
    ): CareOutcome.Applied = CareOutcome.Applied(
        action = action,
        pet = after,
        foodId = foodId,
        xpGained = xpGained,
        stageBefore = before.stage,
        stageAfter = after.stage
    )

    private fun decay(value: Int, amount: Double): Int =
        (value - amount).roundToInt().coerceIn(Pet.MIN_NEED, Pet.MAX_NEED)
}

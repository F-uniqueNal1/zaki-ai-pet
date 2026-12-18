package app.zaki.pet.feature.game.domain

enum class CareAction {
    FEED,
    PLAY,
    REST
}

enum class CareBlockReason {
    TOO_FULL,
    TOO_TIRED,
    ALREADY_HAPPY,
    FULL_OF_ENERGY,
    UNKNOWN_FOOD,
    FOOD_NOT_OWNED,
    STAGE_LOCKED
}

sealed interface CareOutcome {
    data class Applied(
        val action: CareAction,
        val pet: Pet,
        val foodId: String?,
        val xpGained: Int,
        val stageBefore: GrowthStage,
        val stageAfter: GrowthStage
    ) : CareOutcome {
        val grewUp: Boolean
            get() = stageAfter != stageBefore
    }

    data class Blocked(val action: CareAction, val reason: CareBlockReason) : CareOutcome
}

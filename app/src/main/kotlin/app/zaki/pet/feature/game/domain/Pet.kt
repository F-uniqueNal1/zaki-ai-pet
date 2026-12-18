package app.zaki.pet.feature.game.domain

private const val INITIAL_HUNGER = 80
private const val INITIAL_HAPPINESS = 85
private const val INITIAL_ENERGY = 80

data class Pet(
    val xp: Int,
    val hunger: Int,
    val happiness: Int,
    val energy: Int,
    val activeOutfitId: String?,
    val activeRoomThemeId: String,
    val lastUpdatedAtMillis: Long
) {
    val stage: GrowthStage
        get() = GrowthStage.forXp(xp)

    companion object {
        const val MIN_NEED = 0
        const val MAX_NEED = 100

        fun initial(nowMillis: Long, defaultRoomId: String = ShopCatalog.DEFAULT_ROOM_ID): Pet = Pet(
            xp = 0,
            hunger = INITIAL_HUNGER,
            happiness = INITIAL_HAPPINESS,
            energy = INITIAL_ENERGY,
            activeOutfitId = null,
            activeRoomThemeId = defaultRoomId,
            lastUpdatedAtMillis = nowMillis
        )
    }
}

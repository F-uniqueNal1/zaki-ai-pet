package app.zaki.pet.feature.play.domain

import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.ShopCatalog

enum class TreatKind(val foodId: String, val tokenValue: Int, val unlockStage: GrowthStage, val spawnWeight: Int) {
    BERRY(
        foodId = ShopCatalog.FOOD_BERRIES_ID,
        tokenValue = 1,
        unlockStage = GrowthStage.BABY,
        spawnWeight = 6
    ),
    CRICKET(
        foodId = ShopCatalog.FOOD_CRICKET_ID,
        tokenValue = 2,
        unlockStage = GrowthStage.KID,
        spawnWeight = 4
    ),
    FIG(
        foodId = ShopCatalog.FOOD_FIG_ID,
        tokenValue = 2,
        unlockStage = GrowthStage.TEEN,
        spawnWeight = 3
    ),
    POMEGRANATE(
        foodId = ShopCatalog.FOOD_POMEGRANATE_ID,
        tokenValue = 3,
        unlockStage = GrowthStage.ADULT,
        spawnWeight = 2
    )
}

data class TreatsConfig(
    val stage: GrowthStage,
    val fallSpeedPerSecond: Float,
    val spawnIntervalMillis: Long,
    val roundDurationMillis: Long,
    val maxLives: Int,
    val basketWidthFraction: Float,
    val maxSpeedMultiplier: Float,
    val treats: List<TreatKind>
) {
    companion object {
        private const val ROUND_DURATION_MILLIS = 45_000L

        private const val BABY_FALL_SPEED = 0.26f
        private const val BABY_SPAWN_INTERVAL_MILLIS = 1_200L
        private const val BABY_MAX_LIVES = 5
        private const val BABY_BASKET_WIDTH = 0.32f
        private const val BABY_MAX_SPEED_MULTIPLIER = 1.20f

        private const val KID_FALL_SPEED = 0.34f
        private const val KID_SPAWN_INTERVAL_MILLIS = 1_050L
        private const val KID_MAX_LIVES = 4
        private const val KID_BASKET_WIDTH = 0.29f
        private const val KID_MAX_SPEED_MULTIPLIER = 1.22f

        private const val TEEN_FALL_SPEED = 0.42f
        private const val TEEN_SPAWN_INTERVAL_MILLIS = 900L
        private const val TEEN_MAX_LIVES = 3
        private const val TEEN_BASKET_WIDTH = 0.26f
        private const val TEEN_MAX_SPEED_MULTIPLIER = 1.25f

        private const val ADULT_FALL_SPEED = 0.50f
        private const val ADULT_SPAWN_INTERVAL_MILLIS = 780L
        private const val ADULT_MAX_LIVES = 3
        private const val ADULT_BASKET_WIDTH = 0.24f
        private const val ADULT_MAX_SPEED_MULTIPLIER = 1.28f

        fun forStage(stage: GrowthStage): TreatsConfig {
            val treats = TreatKind.entries.filter { kind -> stage.isAtLeast(kind.unlockStage) }
            return when (stage) {
                GrowthStage.BABY -> TreatsConfig(
                    stage = stage,
                    fallSpeedPerSecond = BABY_FALL_SPEED,
                    spawnIntervalMillis = BABY_SPAWN_INTERVAL_MILLIS,
                    roundDurationMillis = ROUND_DURATION_MILLIS,
                    maxLives = BABY_MAX_LIVES,
                    basketWidthFraction = BABY_BASKET_WIDTH,
                    maxSpeedMultiplier = BABY_MAX_SPEED_MULTIPLIER,
                    treats = treats
                )
                GrowthStage.KID -> TreatsConfig(
                    stage = stage,
                    fallSpeedPerSecond = KID_FALL_SPEED,
                    spawnIntervalMillis = KID_SPAWN_INTERVAL_MILLIS,
                    roundDurationMillis = ROUND_DURATION_MILLIS,
                    maxLives = KID_MAX_LIVES,
                    basketWidthFraction = KID_BASKET_WIDTH,
                    maxSpeedMultiplier = KID_MAX_SPEED_MULTIPLIER,
                    treats = treats
                )
                GrowthStage.TEEN -> TreatsConfig(
                    stage = stage,
                    fallSpeedPerSecond = TEEN_FALL_SPEED,
                    spawnIntervalMillis = TEEN_SPAWN_INTERVAL_MILLIS,
                    roundDurationMillis = ROUND_DURATION_MILLIS,
                    maxLives = TEEN_MAX_LIVES,
                    basketWidthFraction = TEEN_BASKET_WIDTH,
                    maxSpeedMultiplier = TEEN_MAX_SPEED_MULTIPLIER,
                    treats = treats
                )
                GrowthStage.ADULT -> TreatsConfig(
                    stage = stage,
                    fallSpeedPerSecond = ADULT_FALL_SPEED,
                    spawnIntervalMillis = ADULT_SPAWN_INTERVAL_MILLIS,
                    roundDurationMillis = ROUND_DURATION_MILLIS,
                    maxLives = ADULT_MAX_LIVES,
                    basketWidthFraction = ADULT_BASKET_WIDTH,
                    maxSpeedMultiplier = ADULT_MAX_SPEED_MULTIPLIER,
                    treats = treats
                )
            }
        }
    }
}

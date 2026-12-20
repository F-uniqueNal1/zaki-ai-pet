package app.zaki.pet.feature.play.domain

import app.zaki.pet.feature.game.domain.GrowthStage

enum class DashPhase {
    READY,
    PLAYING,
    FINISHED
}

enum class DashFinishReason {
    TIME_UP,
    OUT_OF_LIVES
}

enum class DashEntityType {
    TREAT,
    COIN,
    OBSTACLE
}

enum class DashObstacleType {
    LOW,
    HIGH
}

enum class DashLane(val index: Int, val centerFraction: Float) {
    LEFT(index = 0, centerFraction = 0.24f),
    CENTER(index = 1, centerFraction = 0.50f),
    RIGHT(index = 2, centerFraction = 0.76f);

    companion object {
        const val LANE_COUNT = 3

        fun fromIndex(index: Int): DashLane = entries[index.coerceIn(0, entries.lastIndex)]
    }
}

data class DashConfig(
    val stage: GrowthStage,
    val approachSpeedPerSecond: Float,
    val spawnIntervalMillis: Long,
    val roundDurationMillis: Long,
    val maxLives: Int,
    val maxSpeedMultiplier: Float,
    val treats: List<TreatKind>,
    val obstacleChance: Float,
    val coinChance: Float,
    val coinTokenValue: Int = 1
) {
    companion object {
        private const val ROUND_DURATION_MILLIS = 45_000L

        private const val BABY_APPROACH_SPEED = 0.30f
        private const val BABY_SPAWN_INTERVAL_MILLIS = 1_150L
        private const val BABY_MAX_LIVES = 5
        private const val BABY_MAX_SPEED_MULTIPLIER = 1.20f
        private const val BABY_OBSTACLE_CHANCE = 0.18f

        private const val KID_APPROACH_SPEED = 0.38f
        private const val KID_SPAWN_INTERVAL_MILLIS = 1_020L
        private const val KID_MAX_LIVES = 4
        private const val KID_MAX_SPEED_MULTIPLIER = 1.22f
        private const val KID_OBSTACLE_CHANCE = 0.24f

        private const val TEEN_APPROACH_SPEED = 0.46f
        private const val TEEN_SPAWN_INTERVAL_MILLIS = 900L
        private const val TEEN_MAX_LIVES = 3
        private const val TEEN_MAX_SPEED_MULTIPLIER = 1.25f
        private const val TEEN_OBSTACLE_CHANCE = 0.28f

        private const val ADULT_APPROACH_SPEED = 0.54f
        private const val ADULT_SPAWN_INTERVAL_MILLIS = 790L
        private const val ADULT_MAX_LIVES = 3
        private const val ADULT_MAX_SPEED_MULTIPLIER = 1.28f
        private const val ADULT_OBSTACLE_CHANCE = 0.32f

        private const val COIN_CHANCE = 0.16f

        fun forStage(stage: GrowthStage): DashConfig {
            val treats = TreatKind.entries.filter { kind -> stage.isAtLeast(kind.unlockStage) }
            return when (stage) {
                GrowthStage.BABY -> DashConfig(
                    stage = stage,
                    approachSpeedPerSecond = BABY_APPROACH_SPEED,
                    spawnIntervalMillis = BABY_SPAWN_INTERVAL_MILLIS,
                    roundDurationMillis = ROUND_DURATION_MILLIS,
                    maxLives = BABY_MAX_LIVES,
                    maxSpeedMultiplier = BABY_MAX_SPEED_MULTIPLIER,
                    treats = treats,
                    obstacleChance = BABY_OBSTACLE_CHANCE,
                    coinChance = COIN_CHANCE
                )
                GrowthStage.KID -> DashConfig(
                    stage = stage,
                    approachSpeedPerSecond = KID_APPROACH_SPEED,
                    spawnIntervalMillis = KID_SPAWN_INTERVAL_MILLIS,
                    roundDurationMillis = ROUND_DURATION_MILLIS,
                    maxLives = KID_MAX_LIVES,
                    maxSpeedMultiplier = KID_MAX_SPEED_MULTIPLIER,
                    treats = treats,
                    obstacleChance = KID_OBSTACLE_CHANCE,
                    coinChance = COIN_CHANCE
                )
                GrowthStage.TEEN -> DashConfig(
                    stage = stage,
                    approachSpeedPerSecond = TEEN_APPROACH_SPEED,
                    spawnIntervalMillis = TEEN_SPAWN_INTERVAL_MILLIS,
                    roundDurationMillis = ROUND_DURATION_MILLIS,
                    maxLives = TEEN_MAX_LIVES,
                    maxSpeedMultiplier = TEEN_MAX_SPEED_MULTIPLIER,
                    treats = treats,
                    obstacleChance = TEEN_OBSTACLE_CHANCE,
                    coinChance = COIN_CHANCE
                )
                GrowthStage.ADULT -> DashConfig(
                    stage = stage,
                    approachSpeedPerSecond = ADULT_APPROACH_SPEED,
                    spawnIntervalMillis = ADULT_SPAWN_INTERVAL_MILLIS,
                    roundDurationMillis = ROUND_DURATION_MILLIS,
                    maxLives = ADULT_MAX_LIVES,
                    maxSpeedMultiplier = ADULT_MAX_SPEED_MULTIPLIER,
                    treats = treats,
                    obstacleChance = ADULT_OBSTACLE_CHANCE,
                    coinChance = COIN_CHANCE
                )
            }
        }
    }
}

data class DashEntity(
    val id: Long,
    val lane: DashLane,
    val z: Float,
    val type: DashEntityType,
    val treatKind: TreatKind? = null,
    val obstacleType: DashObstacleType? = null
)

data class TreatDashState(
    val config: DashConfig,
    val phase: DashPhase = DashPhase.READY,
    val roundId: Int = 0,
    val lane: DashLane = DashLane.CENTER,
    val entities: List<DashEntity> = emptyList(),
    val score: Int = 0,
    val treatsCaught: Int = 0,
    val coinsCaught: Int = 0,
    val missedTreats: Int = 0,
    val obstaclesHit: Int = 0,
    val combo: Int = 0,
    val bestCombo: Int = 0,
    val lives: Int = config.maxLives,
    val elapsedMillis: Long = 0L,
    val timeRemainingMillis: Long = config.roundDurationMillis,
    val speedMultiplier: Float = 1f,
    val jumpRemainingMillis: Long = 0L,
    val duckRemainingMillis: Long = 0L,
    val finishReason: DashFinishReason? = null
) {
    val maxLives: Int
        get() = config.maxLives

    val timeFraction: Float
        get() = if (config.roundDurationMillis <= 0L) {
            0f
        } else {
            (timeRemainingMillis.toFloat() / config.roundDurationMillis.toFloat()).coerceIn(0f, 1f)
        }

    val caughtCount: Int
        get() = treatsCaught + coinsCaught

    val isJumping: Boolean
        get() = jumpRemainingMillis > 0L

    val isDucking: Boolean
        get() = duckRemainingMillis > 0L

    val comboMultiplier: Int
        get() = 1 + combo / COMBO_TIER

    companion object {
        const val COMBO_TIER = 5
    }
}

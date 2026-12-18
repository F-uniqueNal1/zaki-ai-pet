package app.zaki.pet.feature.play.domain

import kotlin.math.abs
import kotlin.random.Random

enum class FallingTreatsPhase {
    READY,
    PLAYING,
    FINISHED
}

enum class FallingTreatsFinishReason {
    TIME_UP,
    OUT_OF_LIVES
}

data class FallingTreat(val id: Long, val kind: TreatKind, val x: Float, val y: Float)

data class FallingTreatsState(
    val config: TreatsConfig,
    val basketX: Float,
    val phase: FallingTreatsPhase = FallingTreatsPhase.READY,
    val roundId: Int = 0,
    val treats: List<FallingTreat> = emptyList(),
    val score: Int = 0,
    val caughtCount: Int = 0,
    val missedCount: Int = 0,
    val lives: Int = config.maxLives,
    val elapsedMillis: Long = 0L,
    val timeRemainingMillis: Long = config.roundDurationMillis,
    val speedMultiplier: Float = 1f,
    val finishReason: FallingTreatsFinishReason? = null
) {
    val maxLives: Int
        get() = config.maxLives

    val timeFraction: Float
        get() = if (config.roundDurationMillis <= 0L) {
            0f
        } else {
            (timeRemainingMillis.toFloat() / config.roundDurationMillis.toFloat()).coerceIn(0f, 1f)
        }
}

/**
 * Pure Falling Treats simulation. The UI drives it with frame deltas and drags the basket
 * horizontally; catching a treat adds its [TreatKind.tokenValue] to the round score, which
 * is later submitted through the daily-capped mini-game reward hook.
 */
class FallingTreatsEngine(private val config: TreatsConfig, private val random: Random = Random.Default) {
    private var roundId = 0
    private var nextTreatId = 1L
    private var spawnCountdownMillis = 0L

    var state: FallingTreatsState = FallingTreatsState(
        config = config,
        basketX = BASKET_START_X,
        lives = config.maxLives,
        timeRemainingMillis = config.roundDurationMillis
    )
        private set

    init {
        require(config.treats.isNotEmpty()) { "Falling Treats needs at least one treat kind" }
    }

    fun start() {
        roundId += 1
        nextTreatId = 1L
        spawnCountdownMillis = INITIAL_SPAWN_DELAY_MILLIS
        state = FallingTreatsState(
            config = config,
            basketX = BASKET_START_X,
            phase = FallingTreatsPhase.PLAYING,
            roundId = roundId,
            lives = config.maxLives,
            timeRemainingMillis = config.roundDurationMillis
        )
    }

    fun moveBasket(normalizedX: Float) {
        if (state.phase != FallingTreatsPhase.PLAYING) return
        val halfWidth = config.basketWidthFraction / 2f
        val clamped = normalizedX.coerceIn(halfWidth, 1f - halfWidth)
        if (clamped != state.basketX) {
            state = state.copy(basketX = clamped)
        }
    }

    fun update(deltaMillis: Long) {
        if (state.phase != FallingTreatsPhase.PLAYING) return
        if (deltaMillis <= 0L) return
        val delta = deltaMillis.coerceAtMost(MAX_FRAME_DELTA_MILLIS)
        val newElapsed = (state.elapsedMillis + delta).coerceAtMost(config.roundDurationMillis)
        val remaining = (config.roundDurationMillis - newElapsed).coerceAtLeast(0L)
        val progress = newElapsed.toFloat() / config.roundDurationMillis.toFloat()
        val speedMultiplier = 1f + (config.maxSpeedMultiplier - 1f) * progress
        val fallDistance = config.fallSpeedPerSecond * speedMultiplier * (delta.toFloat() / MILLIS_PER_SECOND)
        val catchHalfWidth = config.basketWidthFraction / 2f + CATCH_RADIUS_GRACE
        val advance = advanceTreats(
            treats = state.treats,
            basketCenterX = state.basketX,
            fallDistance = fallDistance,
            catchHalfWidth = catchHalfWidth
        )
        spawnCountdownMillis -= delta
        val nextTreats = advance.surviving + spawnDueTreats()

        val score = state.score + advance.scoreDelta
        val caught = state.caughtCount + advance.caught
        val missed = state.missedCount + advance.missed
        val lives = (state.lives - advance.livesLost).coerceAtLeast(0)
        val finished = lives <= 0 || remaining <= 0L
        state = state.copy(
            phase = if (finished) FallingTreatsPhase.FINISHED else FallingTreatsPhase.PLAYING,
            treats = if (finished) emptyList() else nextTreats,
            score = score,
            caughtCount = caught,
            missedCount = missed,
            lives = lives,
            elapsedMillis = newElapsed,
            timeRemainingMillis = remaining,
            speedMultiplier = speedMultiplier,
            finishReason = when {
                finished && lives <= 0 -> FallingTreatsFinishReason.OUT_OF_LIVES
                finished -> FallingTreatsFinishReason.TIME_UP
                else -> null
            }
        )
    }

    private fun advanceTreats(
        treats: List<FallingTreat>,
        basketCenterX: Float,
        fallDistance: Float,
        catchHalfWidth: Float
    ): TreatAdvance {
        val surviving = mutableListOf<FallingTreat>()
        var scoreDelta = 0
        var caught = 0
        var missed = 0
        var livesLost = 0
        treats.forEach { treat ->
            val newY = treat.y + fallDistance
            when {
                newY >= BASKET_TOP_Y && abs(treat.x - basketCenterX) <= catchHalfWidth -> {
                    scoreDelta += treat.kind.tokenValue
                    caught += 1
                }
                newY > MISS_LINE_Y -> {
                    missed += 1
                    livesLost += 1
                }
                else -> surviving += treat.copy(y = newY)
            }
        }
        return TreatAdvance(
            surviving = surviving,
            scoreDelta = scoreDelta,
            caught = caught,
            missed = missed,
            livesLost = livesLost
        )
    }

    private fun spawnDueTreats(): List<FallingTreat> {
        val spawned = mutableListOf<FallingTreat>()
        var spawnsLeft = MAX_SPAWNS_PER_UPDATE
        while (spawnCountdownMillis <= 0L && spawnsLeft > 0) {
            spawned += spawnTreat()
            spawnCountdownMillis += config.spawnIntervalMillis
            spawnsLeft -= 1
        }
        return spawned
    }

    private fun spawnTreat(): FallingTreat {
        val x = SPAWN_X_MIN + random.nextFloat() * SPAWN_X_SPAN
        val treat = FallingTreat(id = nextTreatId, kind = pickKind(), x = x, y = SPAWN_Y)
        nextTreatId += 1
        return treat
    }

    private data class TreatAdvance(
        val surviving: List<FallingTreat>,
        val scoreDelta: Int,
        val caught: Int,
        val missed: Int,
        val livesLost: Int
    )

    private fun pickKind(): TreatKind {
        val totalWeight = config.treats.sumOf { kind -> kind.spawnWeight }
        var roll = random.nextInt(totalWeight)
        config.treats.forEach { kind ->
            roll -= kind.spawnWeight
            if (roll < 0) return kind
        }
        return config.treats.last()
    }

    companion object {
        const val BASKET_TOP_Y = 0.86f
        const val BASKET_START_X = 0.5f
        private const val MILLIS_PER_SECOND = 1000f
        private const val MAX_FRAME_DELTA_MILLIS = 100L
        private const val INITIAL_SPAWN_DELAY_MILLIS = 350L
        private const val CATCH_RADIUS_GRACE = 0.035f
        private const val MISS_LINE_Y = 1.02f
        private const val SPAWN_X_MIN = 0.09f
        private const val SPAWN_X_MAX = 0.91f
        private const val SPAWN_X_SPAN = SPAWN_X_MAX - SPAWN_X_MIN
        private const val SPAWN_Y = -0.05f
        private const val MAX_SPAWNS_PER_UPDATE = 2
    }
}

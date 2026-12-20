package app.zaki.pet.feature.play.domain

import kotlin.random.Random

/**
 * Pure 3D lane-runner simulation behind “Zaki 3D Treat Dash”. The UI sends frame deltas,
 * lane changes, jumps and ducks; entities rush from the horizon (`z = 1`) toward Zaki (`z = 0`)
 * while the approach speed and score combo climb through the round.
 */
class TreatDashEngine(private val config: DashConfig, private val random: Random = Random.Default) {
    private var roundId = 0
    private var nextEntityId = 1L
    private var spawnCountdownMillis = 0L

    var state: TreatDashState = TreatDashState(config = config, lives = config.maxLives)
        private set

    init {
        require(config.treats.isNotEmpty()) { "Treat Dash needs at least one treat kind" }
        require(config.maxLives > 0) { "Treat Dash needs at least one life" }
        require(config.roundDurationMillis > 0L) { "Treat Dash needs a positive round duration" }
        require(config.obstacleChance in MIN_CHANCE..MAX_CHANCE) { "obstacleChance must be a probability" }
        require(config.coinChance in MIN_CHANCE..MAX_CHANCE) { "coinChance must be a probability" }
        require(config.obstacleChance + config.coinChance <= MAX_CHANCE) { "spawn chances must fit in one roll" }
    }

    fun start() {
        roundId += 1
        nextEntityId = FIRST_ENTITY_ID
        spawnCountdownMillis = INITIAL_SPAWN_DELAY_MILLIS
        state = TreatDashState(
            config = config,
            phase = DashPhase.PLAYING,
            roundId = roundId,
            lives = config.maxLives,
            timeRemainingMillis = config.roundDurationMillis
        )
    }

    fun moveLane(direction: Int) {
        if (state.phase != DashPhase.PLAYING || direction == 0) return
        setLane(DashLane.fromIndex(state.lane.index + direction))
    }

    fun setLane(lane: DashLane) {
        if (state.phase != DashPhase.PLAYING) return
        if (lane != state.lane) {
            state = state.copy(lane = lane)
        }
    }

    fun jump() {
        if (state.phase != DashPhase.PLAYING) return
        state = state.copy(
            jumpRemainingMillis = JUMP_DURATION_MILLIS,
            duckRemainingMillis = 0L
        )
    }

    fun duck() {
        if (state.phase != DashPhase.PLAYING) return
        state = state.copy(
            jumpRemainingMillis = 0L,
            duckRemainingMillis = DUCK_DURATION_MILLIS
        )
    }

    fun update(deltaMillis: Long) {
        if (state.phase != DashPhase.PLAYING) return
        if (deltaMillis <= 0L) return
        val delta = deltaMillis.coerceAtMost(MAX_FRAME_DELTA_MILLIS)
        val current = state
        val newElapsed = (current.elapsedMillis + delta).coerceAtMost(config.roundDurationMillis)
        val remaining = (config.roundDurationMillis - newElapsed).coerceAtLeast(0L)
        val progress = newElapsed.toFloat() / config.roundDurationMillis.toFloat()
        val speedMultiplier = 1f + (config.maxSpeedMultiplier - 1f) * progress
        val distance = config.approachSpeedPerSecond * speedMultiplier * (delta.toFloat() / MILLIS_PER_SECOND)
        val resolution = resolveEntities(
            entities = current.entities,
            distance = distance,
            lane = current.lane,
            jumping = current.jumpRemainingMillis > 0L,
            ducking = current.duckRemainingMillis > 0L,
            startCombo = current.combo
        )
        spawnCountdownMillis -= delta
        val nextEntities = resolution.surviving + spawnDueEntities()
        val lives = (current.lives - resolution.livesLost).coerceAtLeast(0)
        val finished = lives <= 0 || remaining <= 0L
        state = current.copy(
            phase = if (finished) DashPhase.FINISHED else DashPhase.PLAYING,
            entities = if (finished) emptyList() else nextEntities,
            score = current.score + resolution.scoreDelta,
            treatsCaught = current.treatsCaught + resolution.treatsCaught,
            coinsCaught = current.coinsCaught + resolution.coinsCaught,
            missedTreats = current.missedTreats + resolution.missedTreats,
            obstaclesHit = current.obstaclesHit + resolution.obstaclesHit,
            combo = resolution.combo,
            bestCombo = maxOf(current.bestCombo, resolution.bestCombo),
            lives = lives,
            elapsedMillis = newElapsed,
            timeRemainingMillis = remaining,
            speedMultiplier = speedMultiplier,
            jumpRemainingMillis = (current.jumpRemainingMillis - delta).coerceAtLeast(0L),
            duckRemainingMillis = (current.duckRemainingMillis - delta).coerceAtLeast(0L),
            finishReason = when {
                finished && lives <= 0 -> DashFinishReason.OUT_OF_LIVES
                finished -> DashFinishReason.TIME_UP
                else -> null
            }
        )
    }

    private fun resolveEntities(
        entities: List<DashEntity>,
        distance: Float,
        lane: DashLane,
        jumping: Boolean,
        ducking: Boolean,
        startCombo: Int
    ): DashResolution {
        val surviving = mutableListOf<DashEntity>()
        val tally = DashResolutionTally(startCombo)
        for (entity in entities) {
            val newZ = entity.z - distance
            if (newZ > COLLISION_Z) {
                surviving += entity.copy(z = newZ)
            } else {
                resolveCrossedEntity(
                    entity = entity,
                    lane = lane,
                    jumping = jumping,
                    ducking = ducking,
                    tally = tally
                )
            }
        }
        return DashResolution(
            surviving = surviving,
            scoreDelta = tally.scoreDelta,
            treatsCaught = tally.treatsCaught,
            coinsCaught = tally.coinsCaught,
            missedTreats = tally.missedTreats,
            obstaclesHit = tally.obstaclesHit,
            livesLost = tally.livesLost,
            combo = tally.combo,
            bestCombo = maxOf(tally.bestCombo, tally.combo)
        )
    }

    private fun resolveCrossedEntity(
        entity: DashEntity,
        lane: DashLane,
        jumping: Boolean,
        ducking: Boolean,
        tally: DashResolutionTally
    ) {
        val inPlayerLane = entity.lane == lane
        when (entity.type) {
            DashEntityType.TREAT -> resolveTreatCrossing(entity, inPlayerLane, tally)
            DashEntityType.COIN -> resolveCoinCrossing(inPlayerLane, tally)
            DashEntityType.OBSTACLE -> resolveObstacleCrossing(
                obstacleType = entity.obstacleType,
                inPlayerLane = inPlayerLane,
                jumping = jumping,
                ducking = ducking,
                tally = tally
            )
        }
    }

    private fun resolveTreatCrossing(entity: DashEntity, inPlayerLane: Boolean, tally: DashResolutionTally) {
        if (!inPlayerLane) {
            tally.missedTreats += 1
            tally.combo = 0
            return
        }
        val kind = entity.treatKind ?: config.treats.first()
        tally.scoreDelta += kind.tokenValue * comboMultiplier(tally.combo)
        tally.treatsCaught += 1
        tally.combo += 1
        tally.bestCombo = maxOf(tally.bestCombo, tally.combo)
    }

    private fun resolveCoinCrossing(inPlayerLane: Boolean, tally: DashResolutionTally) {
        if (!inPlayerLane) return
        tally.scoreDelta += config.coinTokenValue * comboMultiplier(tally.combo)
        tally.coinsCaught += 1
    }

    private fun resolveObstacleCrossing(
        obstacleType: DashObstacleType?,
        inPlayerLane: Boolean,
        jumping: Boolean,
        ducking: Boolean,
        tally: DashResolutionTally
    ) {
        if (!inPlayerLane) return
        val avoided = when (obstacleType) {
            DashObstacleType.LOW -> jumping
            DashObstacleType.HIGH -> ducking
            null -> false
        }
        if (avoided) return
        tally.obstaclesHit += 1
        tally.livesLost += 1
        tally.combo = 0
    }

    private fun comboMultiplier(combo: Int): Int = 1 + combo / TreatDashState.COMBO_TIER

    private fun spawnDueEntities(): List<DashEntity> {
        val spawned = mutableListOf<DashEntity>()
        var spawnsLeft = MAX_SPAWNS_PER_UPDATE
        while (spawnCountdownMillis <= 0L && spawnsLeft > 0) {
            spawned += spawnEntity()
            spawnCountdownMillis += config.spawnIntervalMillis
            spawnsLeft -= 1
        }
        return spawned
    }

    private fun spawnEntity(): DashEntity {
        val lane = DashLane.fromIndex(random.nextInt(DashLane.LANE_COUNT))
        val roll = random.nextFloat()
        val type = when {
            roll < config.obstacleChance -> DashEntityType.OBSTACLE
            roll < config.obstacleChance + config.coinChance -> DashEntityType.COIN
            else -> DashEntityType.TREAT
        }
        val entity = DashEntity(
            id = nextEntityId,
            lane = lane,
            z = SPAWN_Z,
            type = type,
            treatKind = if (type == DashEntityType.TREAT) pickKind() else null,
            obstacleType = if (type == DashEntityType.OBSTACLE) {
                if (random.nextBoolean()) DashObstacleType.LOW else DashObstacleType.HIGH
            } else {
                null
            }
        )
        nextEntityId += 1
        return entity
    }

    private fun pickKind(): TreatKind {
        val totalWeight = config.treats.sumOf { kind -> kind.spawnWeight }
        var roll = random.nextInt(totalWeight)
        config.treats.forEach { kind ->
            roll -= kind.spawnWeight
            if (roll < 0) return kind
        }
        return config.treats.last()
    }

    private class DashResolutionTally(startCombo: Int) {
        var scoreDelta = 0
        var treatsCaught = 0
        var coinsCaught = 0
        var missedTreats = 0
        var obstaclesHit = 0
        var livesLost = 0
        var combo = startCombo
        var bestCombo = startCombo
    }

    private data class DashResolution(
        val surviving: List<DashEntity>,
        val scoreDelta: Int,
        val treatsCaught: Int,
        val coinsCaught: Int,
        val missedTreats: Int,
        val obstaclesHit: Int,
        val livesLost: Int,
        val combo: Int,
        val bestCombo: Int
    )

    companion object {
        const val JUMP_DURATION_MILLIS = 700L
        const val DUCK_DURATION_MILLIS = 650L
        const val SPAWN_Z = 1f
        const val COLLISION_Z = 0f
        private const val MILLIS_PER_SECOND = 1000f
        private const val MAX_FRAME_DELTA_MILLIS = 100L
        private const val INITIAL_SPAWN_DELAY_MILLIS = 350L
        private const val MAX_SPAWNS_PER_UPDATE = 2
        private const val FIRST_ENTITY_ID = 1L
        private const val MIN_CHANCE = 0f
        private const val MAX_CHANCE = 1f
    }
}

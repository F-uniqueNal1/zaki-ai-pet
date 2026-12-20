package app.zaki.pet.feature.play.domain

import app.zaki.pet.feature.game.domain.GrowthStage
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TreatDashEngineTest {

    @Test
    fun configScalesByStageAndUnlocksTreats() {
        val baby = DashConfig.forStage(GrowthStage.BABY)
        assertConfig(
            config = baby,
            stage = GrowthStage.BABY,
            approachSpeed = 0.30f,
            spawnInterval = 1_150L,
            maxLives = 5,
            maxSpeedMultiplier = 1.20f,
            obstacleChance = 0.18f,
            treats = listOf(TreatKind.BERRY)
        )
        val kid = DashConfig.forStage(GrowthStage.KID)
        assertConfig(
            config = kid,
            stage = GrowthStage.KID,
            approachSpeed = 0.38f,
            spawnInterval = 1_020L,
            maxLives = 4,
            maxSpeedMultiplier = 1.22f,
            obstacleChance = 0.24f,
            treats = listOf(TreatKind.BERRY, TreatKind.CRICKET)
        )
        val teen = DashConfig.forStage(GrowthStage.TEEN)
        assertConfig(
            config = teen,
            stage = GrowthStage.TEEN,
            approachSpeed = 0.46f,
            spawnInterval = 900L,
            maxLives = 3,
            maxSpeedMultiplier = 1.25f,
            obstacleChance = 0.28f,
            treats = listOf(TreatKind.BERRY, TreatKind.CRICKET, TreatKind.FIG)
        )
        val adult = DashConfig.forStage(GrowthStage.ADULT)
        assertConfig(
            config = adult,
            stage = GrowthStage.ADULT,
            approachSpeed = 0.54f,
            spawnInterval = 790L,
            maxLives = 3,
            maxSpeedMultiplier = 1.28f,
            obstacleChance = 0.32f,
            treats = TreatKind.entries
        )
        val stages = listOf(baby, kid, teen, adult)
        assertEquals(listOf(45_000L, 45_000L, 45_000L, 45_000L), stages.map { it.roundDurationMillis })
        assertEquals(listOf(0.16f, 0.16f, 0.16f, 0.16f), stages.map { it.coinChance })
        assertEquals(listOf(1, 1, 1, 1), stages.map { it.coinTokenValue })
        stages.zipWithNext().forEach { (slower, faster) ->
            assertTrue(faster.approachSpeedPerSecond > slower.approachSpeedPerSecond)
            assertTrue(faster.spawnIntervalMillis < slower.spawnIntervalMillis)
            assertTrue(faster.maxLives <= slower.maxLives)
            assertTrue(faster.maxSpeedMultiplier > slower.maxSpeedMultiplier)
            assertTrue(faster.obstacleChance > slower.obstacleChance)
            assertTrue(faster.treats.containsAll(slower.treats))
        }
    }

    @Test
    fun initialStateIsReadyWithFullLivesAndNoEntities() {
        val config = DashConfig.forStage(GrowthStage.BABY)
        val engine = TreatDashEngine(config, Random(7))
        val state = engine.state
        assertEquals(config, state.config)
        assertEquals(DashPhase.READY, state.phase)
        assertEquals(0, state.roundId)
        assertEquals(DashLane.CENTER, state.lane)
        assertEquals(emptyList<DashEntity>(), state.entities)
        assertEquals(0, state.score)
        assertEquals(0, state.treatsCaught)
        assertEquals(0, state.coinsCaught)
        assertEquals(0, state.caughtCount)
        assertEquals(0, state.missedTreats)
        assertEquals(0, state.obstaclesHit)
        assertEquals(0, state.combo)
        assertEquals(0, state.bestCombo)
        assertEquals(1, state.comboMultiplier)
        assertEquals(5, state.lives)
        assertEquals(5, state.maxLives)
        assertEquals(0L, state.elapsedMillis)
        assertEquals(45_000L, state.timeRemainingMillis)
        assertEquals(1f, state.timeFraction, DASH_TEST_TOLERANCE)
        assertEquals(1f, state.speedMultiplier, DASH_TEST_TOLERANCE)
        assertEquals(0L, state.jumpRemainingMillis)
        assertEquals(0L, state.duckRemainingMillis)
        assertFalse(state.isJumping)
        assertFalse(state.isDucking)
        assertNull(state.finishReason)

        engine.moveLane(-1)
        engine.setLane(DashLane.LEFT)
        engine.jump()
        engine.duck()
        engine.update(100L)
        assertEquals(state, engine.state)
    }

    @Test
    fun startResetsRoundAndLaneChangesClampWithinThreeLanes() {
        val config = baseDashConfig(maxLives = 4)
        val engine = TreatDashEngine(config, Random(7))
        engine.start()
        val started = engine.state
        assertEquals(DashPhase.PLAYING, started.phase)
        assertEquals(1, started.roundId)
        assertEquals(DashLane.CENTER, started.lane)
        assertEquals(4, started.lives)
        assertEquals(10_000L, started.timeRemainingMillis)
        assertTrue(started.entities.isEmpty())

        engine.moveLane(-1)
        assertEquals(DashLane.LEFT, engine.state.lane)
        engine.moveLane(-1)
        assertEquals(DashLane.LEFT, engine.state.lane)
        engine.moveLane(1)
        assertEquals(DashLane.CENTER, engine.state.lane)
        engine.moveLane(1)
        assertEquals(DashLane.RIGHT, engine.state.lane)
        engine.moveLane(1)
        assertEquals(DashLane.RIGHT, engine.state.lane)
        engine.setLane(DashLane.LEFT)
        assertEquals(DashLane.LEFT, engine.state.lane)
    }

    @Test
    fun updateClampsDeltaIgnoresNonPositiveAndSpawnsAfterInitialDelay() {
        val config = baseDashConfig(
            approachSpeedPerSecond = 1f,
            spawnIntervalMillis = 2_000L,
            roundDurationMillis = 10_000L,
            maxLives = 2
        )
        val engine = TreatDashEngine(config, Random(7))
        engine.start()

        engine.update(500L)
        assertEquals(100L, engine.state.elapsedMillis)
        assertTrue(engine.state.entities.isEmpty())

        engine.update(0L)
        engine.update(-50L)
        assertEquals(100L, engine.state.elapsedMillis)

        repeat(3) { engine.update(100L) }
        var state = engine.state
        assertEquals(400L, state.elapsedMillis)
        assertEquals(1, state.entities.size)
        val spawned = state.entities.single()
        assertEquals(1L, spawned.id)
        assertEquals(DashEntityType.TREAT, spawned.type)
        assertEquals(TreatKind.BERRY, spawned.treatKind)
        assertNull(spawned.obstacleType)
        assertTrue(spawned.lane in DashLane.entries)
        assertEquals(1f, spawned.z, DASH_TEST_TOLERANCE)

        engine.update(100L)
        state = engine.state
        assertEquals(500L, state.elapsedMillis)
        assertEquals(1, state.entities.size)
        assertEquals(0.9f, state.entities.single().z, DASH_TEST_TOLERANCE)
        assertEquals(9_500L, state.timeRemainingMillis)
    }

    @Test
    fun speedMultiplierRisesWithRoundProgress() {
        val config = baseDashConfig(
            approachSpeedPerSecond = 0.5f,
            spawnIntervalMillis = 5_000L,
            roundDurationMillis = 10_000L,
            maxSpeedMultiplier = 1.5f
        )
        val engine = TreatDashEngine(config, Random(7))
        engine.start()

        engine.update(100L)
        assertEquals(1.005f, engine.state.speedMultiplier, DASH_TEST_TOLERANCE)
        repeat(4) { engine.update(100L) }
        assertEquals(1.025f, engine.state.speedMultiplier, DASH_TEST_TOLERANCE)
    }

    @Test
    fun jumpAndDuckTimersExpireAndOverrideEachOther() {
        val config = baseDashConfig(
            spawnIntervalMillis = 50_000L,
            roundDurationMillis = 50_000L,
            maxLives = 2
        )
        val engine = TreatDashEngine(config, Random(7))
        engine.start()
        engine.jump()
        assertTrue(engine.state.isJumping)
        assertFalse(engine.state.isDucking)
        assertEquals(TreatDashEngine.JUMP_DURATION_MILLIS, engine.state.jumpRemainingMillis)
        engine.update(100L)
        assertEquals(600L, engine.state.jumpRemainingMillis)

        engine.duck()
        assertFalse(engine.state.isJumping)
        assertTrue(engine.state.isDucking)
        assertEquals(0L, engine.state.jumpRemainingMillis)
        assertEquals(TreatDashEngine.DUCK_DURATION_MILLIS, engine.state.duckRemainingMillis)
        engine.update(100L)
        assertEquals(550L, engine.state.duckRemainingMillis)
        repeat(5) { engine.update(100L) }
        assertEquals(50L, engine.state.duckRemainingMillis)
        engine.update(100L)
        assertEquals(0L, engine.state.duckRemainingMillis)
        assertFalse(engine.state.isDucking)

        engine.jump()
        engine.update(100L)
        engine.duck()
        assertTrue(engine.state.isDucking)
        assertEquals(0L, engine.state.jumpRemainingMillis)
    }

    @Test
    fun timerEndsRoundAtTimeUpWithClampedValues() {
        val config = baseDashConfig(
            approachSpeedPerSecond = 0.01f,
            spawnIntervalMillis = 50_000L,
            roundDurationMillis = 1_000L,
            maxLives = 5,
            maxSpeedMultiplier = 1.2f
        )
        val engine = TreatDashEngine(config, Random(7))
        engine.start()
        repeat(9) { engine.update(100L) }
        val almostDone = engine.state
        assertEquals(DashPhase.PLAYING, almostDone.phase)
        assertEquals(100L, almostDone.timeRemainingMillis)
        assertEquals(0.1f, almostDone.timeFraction, DASH_TEST_TOLERANCE)

        engine.update(100L)
        val finished = engine.state
        assertEquals(DashPhase.FINISHED, finished.phase)
        assertEquals(DashFinishReason.TIME_UP, finished.finishReason)
        assertEquals(0L, finished.timeRemainingMillis)
        assertEquals(0f, finished.timeFraction, DASH_TEST_TOLERANCE)
        assertEquals(1_000L, finished.elapsedMillis)
        assertEquals(5, finished.lives)
        assertEquals(1.2f, finished.speedMultiplier, DASH_TEST_TOLERANCE)
        assertTrue(finished.entities.isEmpty())

        engine.update(100L)
        assertEquals(finished, engine.state)
    }

    @Test
    fun engineOnlySpawnsTreatsUnlockedForTheStage() {
        GrowthStage.entries.forEach { stage ->
            val config = DashConfig.forStage(stage)
            val observed = observeSpawnedTreatKinds(stage)
            assertTrue(stage.name, observed.isNotEmpty())
            assertTrue(stage.name, config.treats.containsAll(observed))
            if (stage == GrowthStage.BABY) {
                assertEquals(setOf(TreatKind.BERRY), observed)
            }
        }
    }

    private fun observeSpawnedTreatKinds(stage: GrowthStage): Set<TreatKind> {
        val engine = TreatDashEngine(DashConfig.forStage(stage), Random(5))
        engine.start()
        val observed = mutableSetOf<TreatKind>()
        var guard = 0
        while (engine.state.phase == DashPhase.PLAYING && guard < 400) {
            observed += engine.state.entities.mapNotNull { entity -> entity.treatKind }
            engine.update(100L)
            guard += 1
        }
        return observed
    }

    @Test
    fun restartResetsRoundCountersTimersAndEntities() {
        val config = baseDashConfig(
            approachSpeedPerSecond = 0.3f,
            spawnIntervalMillis = 500L,
            roundDurationMillis = 1_000L,
            maxLives = 2
        )
        val engine = TreatDashEngine(config, Random(7))
        engine.start()
        advanceUntilDashSpawn(engine)
        engine.moveLane(-1)
        engine.jump()
        val roundBefore = engine.state.roundId
        engine.update(100L)

        engine.start()
        val restarted = engine.state
        assertEquals(roundBefore + 1, restarted.roundId)
        assertEquals(DashPhase.PLAYING, restarted.phase)
        assertEquals(DashLane.CENTER, restarted.lane)
        assertEquals(0, restarted.score)
        assertEquals(0, restarted.treatsCaught)
        assertEquals(0, restarted.coinsCaught)
        assertEquals(0, restarted.missedTreats)
        assertEquals(0, restarted.obstaclesHit)
        assertEquals(0, restarted.combo)
        assertEquals(0, restarted.bestCombo)
        assertEquals(0L, restarted.elapsedMillis)
        assertEquals(1_000L, restarted.timeRemainingMillis)
        assertEquals(2, restarted.lives)
        assertEquals(1f, restarted.speedMultiplier, DASH_TEST_TOLERANCE)
        assertEquals(0L, restarted.jumpRemainingMillis)
        assertEquals(0L, restarted.duckRemainingMillis)
        assertTrue(restarted.entities.isEmpty())
        assertNull(restarted.finishReason)
    }

    private fun assertConfig(
        config: DashConfig,
        stage: GrowthStage,
        approachSpeed: Float,
        spawnInterval: Long,
        maxLives: Int,
        maxSpeedMultiplier: Float,
        obstacleChance: Float,
        treats: List<TreatKind>
    ) {
        assertEquals(stage, config.stage)
        assertEquals(approachSpeed, config.approachSpeedPerSecond, DASH_TEST_TOLERANCE)
        assertEquals(spawnInterval, config.spawnIntervalMillis)
        assertEquals(maxLives, config.maxLives)
        assertEquals(maxSpeedMultiplier, config.maxSpeedMultiplier, DASH_TEST_TOLERANCE)
        assertEquals(obstacleChance, config.obstacleChance, DASH_TEST_TOLERANCE)
        assertEquals(treats, config.treats)
    }
}

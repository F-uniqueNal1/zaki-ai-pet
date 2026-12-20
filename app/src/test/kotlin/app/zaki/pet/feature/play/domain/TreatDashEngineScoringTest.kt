package app.zaki.pet.feature.play.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TreatDashEngineScoringTest {

    @Test
    fun catchingTreatAddsTokenValueAndBuildsCombo() {
        TreatKind.entries.forEach { kind ->
            val config = baseDashConfig(
                approachSpeedPerSecond = 1f,
                spawnIntervalMillis = 2_000L,
                roundDurationMillis = 10_000L,
                maxLives = 2,
                treats = listOf(kind)
            )
            val engine = TreatDashEngine(config, Random(7))
            engine.start()
            advanceUntilDashSpawn(engine)

            val target = engine.state.entities.first()
            engine.setLane(target.lane)
            advanceUntilDashNoEntities(engine)

            val state = engine.state
            assertEquals(kind.name, 1, state.treatsCaught)
            assertEquals(kind.name, 0, state.coinsCaught)
            assertEquals(kind.name, 1, state.caughtCount)
            assertEquals(kind.name, kind.tokenValue, state.score)
            assertEquals(kind.name, 1, state.combo)
            assertEquals(kind.name, 1, state.bestCombo)
            assertEquals(kind.name, 1, state.comboMultiplier)
            assertEquals(kind.name, 0, state.missedTreats)
            assertEquals(kind.name, 2, state.lives)
            assertEquals(kind.name, DashPhase.PLAYING, state.phase)
            assertTrue(kind.name, state.entities.isEmpty())
        }
    }

    @Test
    fun fiveCatchComboIncreasesScoreMultiplier() {
        val config = baseDashConfig(
            approachSpeedPerSecond = 3f,
            spawnIntervalMillis = 800L,
            roundDurationMillis = 20_000L,
            maxLives = 5,
            treats = listOf(TreatKind.BERRY)
        )
        val engine = TreatDashEngine(config, Random(11))
        engine.start()
        var guard = 0
        while (engine.state.treatsCaught < 6 && engine.state.phase == DashPhase.PLAYING && guard < 400) {
            engine.state.entities.lastOrNull()?.let { entity -> engine.setLane(entity.lane) }
            engine.update(100L)
            guard += 1
        }
        val state = engine.state
        assertEquals(6, state.treatsCaught)
        assertEquals(6, state.combo)
        assertEquals(6, state.bestCombo)
        assertEquals(2, state.comboMultiplier)
        assertEquals(7, state.score)
        assertEquals(0, state.missedTreats)
    }

    @Test
    fun missingTreatResetsComboWithoutCostingALife() {
        val config = baseDashConfig(
            approachSpeedPerSecond = 3f,
            spawnIntervalMillis = 800L,
            roundDurationMillis = 10_000L,
            maxLives = 3,
            treats = listOf(TreatKind.BERRY)
        )
        val engine = TreatDashEngine(config, Random(13))
        engine.start()
        var guard = 0
        while (engine.state.treatsCaught < 1 && engine.state.phase == DashPhase.PLAYING && guard < 200) {
            engine.state.entities.lastOrNull()?.let { entity -> engine.setLane(entity.lane) }
            engine.update(100L)
            guard += 1
        }
        assertEquals(1, engine.state.combo)
        val comboAfterCatch = engine.state.combo
        engine.update(100L)
        while (engine.state.entities.isEmpty() && engine.state.phase == DashPhase.PLAYING && guard < 300) {
            engine.update(100L)
            guard += 1
        }
        val missedTarget = engine.state.entities.firstOrNull()
            ?: error("expected another treat to spawn")
        val avoidLane = if (missedTarget.lane == DashLane.LEFT) DashLane.RIGHT else DashLane.LEFT
        engine.setLane(avoidLane)
        advanceUntilDashNoEntities(engine)
        val state = engine.state
        assertEquals(comboAfterCatch, state.bestCombo)
        assertEquals(0, state.combo)
        assertEquals(1, state.missedTreats)
        assertEquals(1, state.treatsCaught)
        assertEquals(3, state.lives)
        assertEquals(DashPhase.PLAYING, state.phase)
    }

    @Test
    fun coinsAddScoreCountAsCaughtAndDoNotBuildOrBreakCombo() {
        val config = baseDashConfig(
            approachSpeedPerSecond = 1f,
            spawnIntervalMillis = 2_000L,
            roundDurationMillis = 10_000L,
            maxLives = 2,
            coinChance = 1f,
            coinTokenValue = 2
        )
        val engine = TreatDashEngine(config, Random(7))
        engine.start()
        advanceUntilDashSpawn(engine)
        val coin = engine.state.entities.single()
        assertEquals(DashEntityType.COIN, coin.type)
        assertNull(coin.treatKind)
        engine.setLane(coin.lane)
        advanceUntilDashNoEntities(engine)
        var state = engine.state
        assertEquals(1, state.coinsCaught)
        assertEquals(0, state.treatsCaught)
        assertEquals(1, state.caughtCount)
        assertEquals(2, state.score)
        assertEquals(0, state.combo)
        assertEquals(2, state.lives)

        advanceUntilDashSpawn(engine)
        val missedCoin = engine.state.entities.first()
        val avoidLane = if (missedCoin.lane == DashLane.LEFT) DashLane.RIGHT else DashLane.LEFT
        engine.setLane(avoidLane)
        advanceUntilDashNoEntities(engine)
        state = engine.state
        assertEquals(2, state.score)
        assertEquals(1, state.coinsCaught)
        assertEquals(0, state.missedTreats)
        assertEquals(2, state.lives)
    }

    @Test
    fun spawnTypeRespectsObstacleAndCoinChances() {
        val obstacleEngine = TreatDashEngine(baseDashConfig(obstacleChance = 1f), Random(3))
        obstacleEngine.start()
        advanceUntilDashSpawn(obstacleEngine)
        val obstacle = obstacleEngine.state.entities.single()
        assertEquals(DashEntityType.OBSTACLE, obstacle.type)
        assertNull(obstacle.treatKind)
        assertTrue(obstacle.obstacleType != null)

        val coinEngine = TreatDashEngine(baseDashConfig(coinChance = 1f), Random(3))
        coinEngine.start()
        advanceUntilDashSpawn(coinEngine)
        val coin = coinEngine.state.entities.single()
        assertEquals(DashEntityType.COIN, coin.type)
        assertNull(coin.obstacleType)

        val treatEngine = TreatDashEngine(baseDashConfig(), Random(3))
        treatEngine.start()
        advanceUntilDashSpawn(treatEngine)
        val treat = treatEngine.state.entities.single()
        assertEquals(DashEntityType.TREAT, treat.type)
        assertNull(treat.obstacleType)
        assertEquals(TreatKind.BERRY, treat.treatKind)
    }

    @Test
    fun jumpingAvoidsLowObstacleAndDuckingAvoidsHighObstacle() {
        val coveredTypes = mutableSetOf<DashObstacleType>()
        for (seed in 1..12) {
            val engine = TreatDashEngine(
                baseDashConfig(obstacleChance = 1f, maxLives = 2, approachSpeedPerSecond = 1f),
                Random(seed)
            )
            engine.start()
            advanceUntilDashSpawn(engine)
            val obstacle = engine.state.entities.single()
            val obstacleType = obstacle.obstacleType ?: error("obstacle without type")
            coveredTypes += obstacleType
            engine.setLane(obstacle.lane)
            advanceUntilDashCloseToPlayer(engine)
            assertEquals("obstacle should still be active", 1, engine.state.entities.size)
            when (obstacleType) {
                DashObstacleType.LOW -> engine.jump()
                DashObstacleType.HIGH -> engine.duck()
            }
            advanceUntilDashNoEntities(engine)
            val state = engine.state
            assertEquals(0, state.obstaclesHit)
            assertEquals(2, state.lives)
            assertEquals(DashPhase.PLAYING, state.phase)
            if (coveredTypes.size == DashObstacleType.entries.size) break
        }
        assertEquals(DashObstacleType.entries.toSet(), coveredTypes)
    }

    @Test
    fun hittingObstacleCostsLifeResetsComboAndCanEndRound() {
        val config = baseDashConfig(
            obstacleChance = 1f,
            maxLives = 1,
            approachSpeedPerSecond = 1f,
            spawnIntervalMillis = 5_000L,
            roundDurationMillis = 20_000L
        )
        val engine = TreatDashEngine(config, Random(19))
        engine.start()
        advanceUntilDashSpawn(engine)
        val obstacle = engine.state.entities.single()
        engine.setLane(obstacle.lane)
        advanceUntilDashCloseToPlayer(engine)
        when (obstacle.obstacleType) {
            DashObstacleType.LOW -> engine.duck()
            DashObstacleType.HIGH -> engine.jump()
            null -> error("obstacle without type")
        }
        advanceUntilDashFinished(engine)
        val state = engine.state
        assertEquals(DashPhase.FINISHED, state.phase)
        assertEquals(DashFinishReason.OUT_OF_LIVES, state.finishReason)
        assertEquals(0, state.lives)
        assertEquals(1, state.obstaclesHit)
        assertEquals(0, state.combo)
        assertTrue(state.entities.isEmpty())
        val finished = engine.state
        engine.setLane(DashLane.LEFT)
        engine.jump()
        engine.update(100L)
        assertEquals(finished, engine.state)
    }

    @Test
    fun obstaclesInOtherLanesAreIgnored() {
        val config = baseDashConfig(
            obstacleChance = 1f,
            maxLives = 2,
            approachSpeedPerSecond = 2f,
            spawnIntervalMillis = 5_000L
        )
        val engine = TreatDashEngine(config, Random(19))
        engine.start()
        advanceUntilDashSpawn(engine)
        val obstacle = engine.state.entities.single()
        engine.setLane(if (obstacle.lane == DashLane.LEFT) DashLane.RIGHT else DashLane.LEFT)
        advanceUntilDashNoEntities(engine)
        val state = engine.state
        assertEquals(0, state.obstaclesHit)
        assertEquals(2, state.lives)
        assertEquals(DashPhase.PLAYING, state.phase)
    }
}

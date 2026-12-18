package app.zaki.pet.feature.play.domain

import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.ShopCatalog
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FallingTreatsEngineTest {

    @Test
    fun treatKindsExposeValuesWeightsAndUnlockStages() {
        assertEquals(4, TreatKind.entries.size)
        assertEquals(ShopCatalog.FOOD_BERRIES_ID, TreatKind.BERRY.foodId)
        assertEquals(1, TreatKind.BERRY.tokenValue)
        assertEquals(GrowthStage.BABY, TreatKind.BERRY.unlockStage)

        assertEquals(ShopCatalog.FOOD_CRICKET_ID, TreatKind.CRICKET.foodId)
        assertEquals(2, TreatKind.CRICKET.tokenValue)
        assertEquals(GrowthStage.KID, TreatKind.CRICKET.unlockStage)

        assertEquals(ShopCatalog.FOOD_FIG_ID, TreatKind.FIG.foodId)
        assertEquals(2, TreatKind.FIG.tokenValue)
        assertEquals(GrowthStage.TEEN, TreatKind.FIG.unlockStage)

        assertEquals(ShopCatalog.FOOD_POMEGRANATE_ID, TreatKind.POMEGRANATE.foodId)
        assertEquals(3, TreatKind.POMEGRANATE.tokenValue)
        assertEquals(GrowthStage.ADULT, TreatKind.POMEGRANATE.unlockStage)

        val weights = TreatKind.entries.map { kind -> kind.spawnWeight }
        assertEquals(listOf(6, 4, 3, 2), weights)
    }

    @Test
    fun configScalesByStageAndUnlocksTreats() {
        val baby = TreatsConfig.forStage(GrowthStage.BABY)
        assertConfig(
            config = baby,
            stage = GrowthStage.BABY,
            fallSpeed = 0.26f,
            spawnInterval = 1200L,
            maxLives = 5,
            basketWidth = 0.32f,
            maxSpeedMultiplier = 1.20f,
            treats = listOf(TreatKind.BERRY)
        )
        val kid = TreatsConfig.forStage(GrowthStage.KID)
        assertConfig(
            config = kid,
            stage = GrowthStage.KID,
            fallSpeed = 0.34f,
            spawnInterval = 1050L,
            maxLives = 4,
            basketWidth = 0.29f,
            maxSpeedMultiplier = 1.22f,
            treats = listOf(TreatKind.BERRY, TreatKind.CRICKET)
        )
        val teen = TreatsConfig.forStage(GrowthStage.TEEN)
        assertConfig(
            config = teen,
            stage = GrowthStage.TEEN,
            fallSpeed = 0.42f,
            spawnInterval = 900L,
            maxLives = 3,
            basketWidth = 0.26f,
            maxSpeedMultiplier = 1.25f,
            treats = listOf(TreatKind.BERRY, TreatKind.CRICKET, TreatKind.FIG)
        )
        val adult = TreatsConfig.forStage(GrowthStage.ADULT)
        assertConfig(
            config = adult,
            stage = GrowthStage.ADULT,
            fallSpeed = 0.50f,
            spawnInterval = 780L,
            maxLives = 3,
            basketWidth = 0.24f,
            maxSpeedMultiplier = 1.28f,
            treats = TreatKind.entries
        )
        val stages = listOf(baby, kid, teen, adult)
        assertEquals(listOf(45_000L, 45_000L, 45_000L, 45_000L), stages.map { it.roundDurationMillis })
        stages.zipWithNext().forEach { (slower, faster) ->
            assertTrue(faster.fallSpeedPerSecond > slower.fallSpeedPerSecond)
            assertTrue(faster.spawnIntervalMillis < slower.spawnIntervalMillis)
            assertTrue(faster.maxLives <= slower.maxLives)
            assertTrue(faster.basketWidthFraction < slower.basketWidthFraction)
            assertTrue(faster.maxSpeedMultiplier > slower.maxSpeedMultiplier)
        }
    }

    @Test
    fun initialStateIsReadyAtCenterWithFullTimer() {
        val config = TreatsConfig.forStage(GrowthStage.BABY)
        val engine = FallingTreatsEngine(config, Random(7))
        val state = engine.state
        assertEquals(config, state.config)
        assertEquals(FallingTreatsPhase.READY, state.phase)
        assertEquals(0, state.roundId)
        assertEquals(0.5f, state.basketX, TOLERANCE)
        assertEquals(0, state.score)
        assertEquals(0, state.caughtCount)
        assertEquals(0, state.missedCount)
        assertEquals(5, state.lives)
        assertEquals(5, state.maxLives)
        assertEquals(0L, state.elapsedMillis)
        assertEquals(45_000L, state.timeRemainingMillis)
        assertEquals(1f, state.timeFraction, TOLERANCE)
        assertEquals(1f, state.speedMultiplier, TOLERANCE)
        assertEquals(emptyList<FallingTreat>(), state.treats)
        assertNull(state.finishReason)

        engine.moveBasket(0.2f)
        assertEquals(0.5f, engine.state.basketX, TOLERANCE)
        engine.update(100L)
        assertEquals(state, engine.state)
    }

    @Test
    fun startResetsRoundAndClampsBasketMovement() {
        val config = TreatsConfig.forStage(GrowthStage.KID)
        val engine = FallingTreatsEngine(config, Random(7))
        engine.start()
        val started = engine.state
        assertEquals(FallingTreatsPhase.PLAYING, started.phase)
        assertEquals(1, started.roundId)
        assertEquals(0.5f, started.basketX, TOLERANCE)
        assertEquals(4, started.lives)
        assertEquals(45_000L, started.timeRemainingMillis)
        assertTrue(started.treats.isEmpty())

        val halfWidth = config.basketWidthFraction / 2f
        engine.moveBasket(-2f)
        assertEquals(halfWidth, engine.state.basketX, TOLERANCE)
        engine.moveBasket(4f)
        assertEquals(1f - halfWidth, engine.state.basketX, TOLERANCE)
        engine.moveBasket(0.4f)
        assertEquals(0.4f, engine.state.basketX, TOLERANCE)
    }

    @Test
    fun updateClampsDeltaIgnoresNonPositiveDeltaAndSpawnsAfterInitialDelay() {
        val config = baseConfig(
            spawnIntervalMillis = 2000L,
            roundDurationMillis = 10_000L,
            maxLives = 2
        )
        val engine = FallingTreatsEngine(config, Random(7))
        engine.start()

        engine.update(500L)
        assertEquals(100L, engine.state.elapsedMillis)
        assertTrue(engine.state.treats.isEmpty())

        engine.update(0L)
        engine.update(-50L)
        assertEquals(100L, engine.state.elapsedMillis)

        repeat(3) { engine.update(100L) }
        var state = engine.state
        assertEquals(400L, state.elapsedMillis)
        assertEquals(1, state.treats.size)
        val spawned = state.treats.single()
        assertEquals(1L, spawned.id)
        assertEquals(TreatKind.BERRY, spawned.kind)
        assertEquals(-0.05f, spawned.y, TOLERANCE)
        assertTrue(spawned.x in 0.09f..0.91f)

        engine.update(100L)
        state = engine.state
        assertEquals(500L, state.elapsedMillis)
        assertEquals(1, state.treats.size)
        assertEquals(0.05f, state.treats.single().y, TOLERANCE)
        assertEquals(9_500L, state.timeRemainingMillis)
    }

    @Test
    fun speedMultiplierRisesWithRoundProgress() {
        val config = baseConfig(
            fallSpeedPerSecond = 0.5f,
            spawnIntervalMillis = 5000L,
            roundDurationMillis = 10_000L,
            maxSpeedMultiplier = 1.5f
        )
        val engine = FallingTreatsEngine(config, Random(7))
        engine.start()

        engine.update(100L)
        assertEquals(1.005f, engine.state.speedMultiplier, TOLERANCE)
        repeat(4) { engine.update(100L) }
        assertEquals(1.025f, engine.state.speedMultiplier, TOLERANCE)
    }

    @Test
    fun catchingTreatAddsTokenValueAndDoesNotCostALife() {
        TreatKind.entries.forEach { kind ->
            val config = baseConfig(
                spawnIntervalMillis = 2000L,
                roundDurationMillis = 10_000L,
                maxLives = 2,
                basketWidthFraction = 0.4f,
                treats = listOf(kind)
            )
            val engine = FallingTreatsEngine(config, Random(7))
            engine.start()
            advanceUntilSpawn(engine)

            val target = engine.state.treats.first()
            engine.moveBasket(target.x)
            var guard = 0
            while (engine.state.caughtCount == 0 && engine.state.phase == FallingTreatsPhase.PLAYING && guard < 20) {
                engine.update(100L)
                guard += 1
            }

            val state = engine.state
            assertEquals(kind.name, 1, state.caughtCount)
            assertEquals(kind.name, kind.tokenValue, state.score)
            assertEquals(kind.name, 0, state.missedCount)
            assertEquals(kind.name, 2, state.lives)
            assertEquals(kind.name, FallingTreatsPhase.PLAYING, state.phase)
            assertTrue(kind.name, state.treats.isEmpty())
        }
    }

    @Test
    fun missingTreatCostsALifeAndEndsRoundWhenOutOfLives() {
        val config = baseConfig(
            spawnIntervalMillis = 5000L,
            roundDurationMillis = 20_000L,
            maxLives = 1,
            basketWidthFraction = 0.2f
        )
        val engine = FallingTreatsEngine(config, Random(7))
        engine.start()
        advanceUntilSpawn(engine)

        val target = engine.state.treats.first()
        engine.moveBasket(if (target.x < 0.5f) 1f else 0f)
        var guard = 0
        while (engine.state.phase == FallingTreatsPhase.PLAYING && guard < 30) {
            engine.update(100L)
            guard += 1
        }

        val state = engine.state
        assertEquals(FallingTreatsPhase.FINISHED, state.phase)
        assertEquals(FallingTreatsFinishReason.OUT_OF_LIVES, state.finishReason)
        assertEquals(0, state.lives)
        assertEquals(1, state.missedCount)
        assertEquals(0, state.caughtCount)
        assertEquals(0, state.score)
        assertTrue(state.treats.isEmpty())

        val finishedBasket = state.basketX
        val finishedElapsed = state.elapsedMillis
        engine.moveBasket(0.5f)
        engine.update(100L)
        assertEquals(finishedBasket, engine.state.basketX, TOLERANCE)
        assertEquals(finishedElapsed, engine.state.elapsedMillis)
    }

    @Test
    fun timerEndsRoundAtTimeUpWithClampedValues() {
        val config = baseConfig(
            fallSpeedPerSecond = 0.01f,
            spawnIntervalMillis = 50_000L,
            roundDurationMillis = 1000L,
            maxLives = 5,
            maxSpeedMultiplier = 1.2f
        )
        val engine = FallingTreatsEngine(config, Random(7))
        engine.start()

        repeat(9) { engine.update(100L) }
        val almostDone = engine.state
        assertEquals(FallingTreatsPhase.PLAYING, almostDone.phase)
        assertEquals(100L, almostDone.timeRemainingMillis)
        assertEquals(0.1f, almostDone.timeFraction, TOLERANCE)

        engine.update(100L)
        val finished = engine.state
        assertEquals(FallingTreatsPhase.FINISHED, finished.phase)
        assertEquals(FallingTreatsFinishReason.TIME_UP, finished.finishReason)
        assertEquals(0L, finished.timeRemainingMillis)
        assertEquals(0f, finished.timeFraction, TOLERANCE)
        assertEquals(1000L, finished.elapsedMillis)
        assertEquals(5, finished.lives)
        assertEquals(1.2f, finished.speedMultiplier, TOLERANCE)
        assertTrue(finished.treats.isEmpty())

        engine.update(100L)
        assertEquals(finished, engine.state)
    }

    @Test
    fun engineOnlySpawnsTreatsUnlockedForTheStage() {
        GrowthStage.entries.forEach { stage ->
            val config = TreatsConfig.forStage(stage)
            val engine = FallingTreatsEngine(config, Random(5))
            engine.start()
            val observed = mutableSetOf<TreatKind>()
            var guard = 0
            while (engine.state.phase == FallingTreatsPhase.PLAYING && guard < 150) {
                engine.update(100L)
                engine.state.treats.forEach { treat -> observed += treat.kind }
                guard += 1
            }
            assertTrue(stage.name, observed.isNotEmpty())
            assertTrue(stage.name, config.treats.containsAll(observed))
            if (stage == GrowthStage.BABY) {
                assertEquals(setOf(TreatKind.BERRY), observed)
            }
        }
    }

    @Test
    fun restartResetsRoundCountersAndTimer() {
        val config = baseConfig(
            fallSpeedPerSecond = 0.2f,
            spawnIntervalMillis = 5000L,
            roundDurationMillis = 1000L,
            maxLives = 2
        )
        val engine = FallingTreatsEngine(config, Random(7))
        engine.start()
        advanceUntilSpawn(engine)
        engine.moveBasket(0.4f)
        val roundBefore = engine.state.roundId

        engine.start()
        val restarted = engine.state
        assertEquals(roundBefore + 1, restarted.roundId)
        assertEquals(FallingTreatsPhase.PLAYING, restarted.phase)
        assertEquals(0.5f, restarted.basketX, TOLERANCE)
        assertEquals(0, restarted.score)
        assertEquals(0, restarted.caughtCount)
        assertEquals(0, restarted.missedCount)
        assertEquals(0L, restarted.elapsedMillis)
        assertEquals(1000L, restarted.timeRemainingMillis)
        assertEquals(2, restarted.lives)
        assertEquals(1f, restarted.speedMultiplier, TOLERANCE)
        assertTrue(restarted.treats.isEmpty())
        assertNull(restarted.finishReason)
    }

    private fun assertConfig(
        config: TreatsConfig,
        stage: GrowthStage,
        fallSpeed: Float,
        spawnInterval: Long,
        maxLives: Int,
        basketWidth: Float,
        maxSpeedMultiplier: Float,
        treats: List<TreatKind>
    ) {
        assertEquals(stage, config.stage)
        assertEquals(fallSpeed, config.fallSpeedPerSecond, TOLERANCE)
        assertEquals(spawnInterval, config.spawnIntervalMillis)
        assertEquals(maxLives, config.maxLives)
        assertEquals(basketWidth, config.basketWidthFraction, TOLERANCE)
        assertEquals(maxSpeedMultiplier, config.maxSpeedMultiplier, TOLERANCE)
        assertEquals(treats, config.treats)
    }

    private fun baseConfig(
        fallSpeedPerSecond: Float = 1f,
        spawnIntervalMillis: Long = 2_000L,
        roundDurationMillis: Long = 10_000L,
        maxLives: Int = 2,
        basketWidthFraction: Float = 0.4f,
        maxSpeedMultiplier: Float = 1f,
        treats: List<TreatKind> = listOf(TreatKind.BERRY)
    ): TreatsConfig = TreatsConfig(
        stage = GrowthStage.BABY,
        fallSpeedPerSecond = fallSpeedPerSecond,
        spawnIntervalMillis = spawnIntervalMillis,
        roundDurationMillis = roundDurationMillis,
        maxLives = maxLives,
        basketWidthFraction = basketWidthFraction,
        maxSpeedMultiplier = maxSpeedMultiplier,
        treats = treats
    )

    private fun advanceUntilSpawn(engine: FallingTreatsEngine) {
        var guard = 0
        while (engine.state.treats.isEmpty() && engine.state.phase == FallingTreatsPhase.PLAYING && guard < 20) {
            engine.update(100L)
            guard += 1
        }
        assertTrue("expected a spawned treat", engine.state.treats.isNotEmpty())
    }

    companion object {
        private const val TOLERANCE = 0.0001f
    }
}

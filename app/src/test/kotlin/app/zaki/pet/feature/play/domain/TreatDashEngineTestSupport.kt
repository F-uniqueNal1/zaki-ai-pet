package app.zaki.pet.feature.play.domain

import app.zaki.pet.feature.game.domain.GrowthStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal const val DASH_TEST_TOLERANCE = 0.0001f

internal fun baseDashConfig(
    approachSpeedPerSecond: Float = 1f,
    spawnIntervalMillis: Long = 2_000L,
    roundDurationMillis: Long = 10_000L,
    maxLives: Int = 2,
    maxSpeedMultiplier: Float = 1f,
    obstacleChance: Float = 0f,
    coinChance: Float = 0f,
    coinTokenValue: Int = 1,
    treats: List<TreatKind> = listOf(TreatKind.BERRY)
): DashConfig = DashConfig(
    stage = GrowthStage.BABY,
    approachSpeedPerSecond = approachSpeedPerSecond,
    spawnIntervalMillis = spawnIntervalMillis,
    roundDurationMillis = roundDurationMillis,
    maxLives = maxLives,
    maxSpeedMultiplier = maxSpeedMultiplier,
    treats = treats,
    obstacleChance = obstacleChance,
    coinChance = coinChance,
    coinTokenValue = coinTokenValue
)

internal fun advanceUntilDashSpawn(engine: TreatDashEngine) {
    var guard = 0
    while (engine.state.entities.isEmpty() && engine.state.phase == DashPhase.PLAYING && guard < 30) {
        engine.update(100L)
        guard += 1
    }
    assertTrue("expected a spawned entity", engine.state.entities.isNotEmpty())
}

internal fun advanceUntilDashNoEntities(engine: TreatDashEngine) {
    var guard = 0
    while (engine.state.entities.isNotEmpty() && engine.state.phase == DashPhase.PLAYING && guard < 40) {
        engine.update(100L)
        guard += 1
    }
    assertTrue("expected entities to resolve", engine.state.entities.isEmpty())
}

internal fun advanceUntilDashCloseToPlayer(engine: TreatDashEngine) {
    var guard = 0
    while (engine.state.phase == DashPhase.PLAYING && guard < 40) {
        val entity = engine.state.entities.firstOrNull()
        if (entity == null || entity.z <= 0.22f) break
        engine.update(100L)
        guard += 1
    }
}

internal fun advanceUntilDashFinished(engine: TreatDashEngine) {
    var guard = 0
    while (engine.state.phase == DashPhase.PLAYING && guard < 40) {
        engine.update(100L)
        guard += 1
    }
    assertEquals(DashPhase.FINISHED, engine.state.phase)
}

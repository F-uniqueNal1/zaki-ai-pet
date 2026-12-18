package app.zaki.pet.feature.game.data

import app.zaki.pet.feature.game.domain.GameClock
import java.time.LocalDate
import javax.inject.Inject

class SystemGameClock @Inject constructor() : GameClock {
    override fun nowMillis(): Long = System.currentTimeMillis()

    override fun todayEpochDay(): Long = LocalDate.now().toEpochDay()
}

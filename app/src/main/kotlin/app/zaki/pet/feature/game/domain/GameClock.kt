package app.zaki.pet.feature.game.domain

interface GameClock {
    fun nowMillis(): Long

    fun todayEpochDay(): Long
}

package app.zaki.pet.feature.game.domain

private const val KID_MIN_XP = 120
private const val TEEN_MIN_XP = 350
private const val ADULT_MIN_XP = 800

enum class GrowthStage(val minXp: Int) {
    BABY(minXp = 0),
    KID(minXp = KID_MIN_XP),
    TEEN(minXp = TEEN_MIN_XP),
    ADULT(minXp = ADULT_MIN_XP)
    ;

    val next: GrowthStage?
        get() = entries.getOrNull(ordinal + 1)

    val isMaxStage: Boolean
        get() = next == null

    fun isAtLeast(other: GrowthStage): Boolean = ordinal >= other.ordinal

    fun progressWithinStage(xp: Int): Float {
        val nextStage = next ?: return 1f
        val span = nextStage.minXp - minXp
        val gained = (xp - minXp).coerceIn(0, span)
        return gained.toFloat() / span.toFloat()
    }

    fun xpRemainingInStage(xp: Int): Int? {
        val nextStage = next ?: return null
        return (nextStage.minXp - xp.coerceAtLeast(0)).coerceAtLeast(0)
    }

    companion object {
        fun forXp(xp: Int): GrowthStage {
            val safeXp = xp.coerceAtLeast(0)
            return entries.last { stage -> safeXp >= stage.minXp }
        }
    }
}

package app.zaki.pet.feature.game.domain

private const val DAY_ONE_TOKENS = 20
private const val DAY_TWO_TOKENS = 25
private const val DAY_THREE_TOKENS = 30
private const val DAY_FOUR_TOKENS = 35
private const val DAY_FIVE_TOKENS = 40
private const val DAY_SIX_TOKENS = 45
private const val DAY_SEVEN_TOKENS = 60
private const val CYCLE_DAYS = 7

data class DailyReward(val day: Int, val tokens: Int)

data class DailyRewardPreview(val alreadyClaimed: Boolean, val reward: DailyReward, val nextStreak: Int)

sealed interface DailyRewardOutcome {
    data class Claimed(val reward: DailyReward, val streak: Int) : DailyRewardOutcome
    data class AlreadyClaimed(val streak: Int) : DailyRewardOutcome
}

object DailyRewardRules {
    private val rewards = listOf(
        DAY_ONE_TOKENS,
        DAY_TWO_TOKENS,
        DAY_THREE_TOKENS,
        DAY_FOUR_TOKENS,
        DAY_FIVE_TOKENS,
        DAY_SIX_TOKENS,
        DAY_SEVEN_TOKENS
    )

    fun rewardForStreak(streak: Int): DailyReward {
        val safeStreak = streak.coerceAtLeast(1)
        val day = ((safeStreak - 1) % CYCLE_DAYS) + 1
        return DailyReward(day = day, tokens = rewards[day - 1])
    }

    fun preview(lastClaimEpochDay: Long?, previousStreak: Int, todayEpochDay: Long): DailyRewardPreview {
        val alreadyClaimed = lastClaimEpochDay == todayEpochDay
        val continuesStreak = lastClaimEpochDay == todayEpochDay - 1
        val nextStreak = when {
            alreadyClaimed -> previousStreak.coerceAtLeast(1)
            continuesStreak -> previousStreak.coerceAtLeast(0) + 1
            else -> 1
        }
        return DailyRewardPreview(
            alreadyClaimed = alreadyClaimed,
            reward = rewardForStreak(nextStreak),
            nextStreak = nextStreak
        )
    }
}

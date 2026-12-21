package app.zaki.pet.feature.game.domain

private const val DAYS_IN_CYCLE = 7
private const val REWARD_FIVE = 5
private const val REWARD_TEN = 10
private const val REWARD_FIFTEEN = 15
private const val REWARD_TWENTY = 20
private const val REWARD_THIRTY = 30
private const val REWARD_FIFTY = 50

data class SpinWheelSegment(val index: Int, val tokens: Int)

sealed interface SpinOutcome {
    data class Granted(val segmentIndex: Int, val tokens: Int, val balance: Int) : SpinOutcome
    data class AlreadySpun(val nextSpinEpochDay: Long) : SpinOutcome
    data object BalanceLimitReached : SpinOutcome
    data object InvalidSegment : SpinOutcome
}

object SpinWheelRules {
    private val rewards = listOf(
        REWARD_FIVE,
        REWARD_TEN,
        REWARD_FIFTEEN,
        REWARD_TWENTY,
        REWARD_TEN,
        REWARD_THIRTY,
        REWARD_FIFTEEN,
        REWARD_FIFTY
    )

    val segments: List<SpinWheelSegment> = rewards.mapIndexed { index, tokens ->
        SpinWheelSegment(index = index, tokens = tokens)
    }

    fun segmentCount(): Int = segments.size

    fun canSpin(lastSpinEpochDay: Long?, todayEpochDay: Long): Boolean = lastSpinEpochDay != todayEpochDay

    fun segmentAt(index: Int): SpinWheelSegment? = segments.getOrNull(index)

    fun resolve(segmentIndex: Int, lastSpinEpochDay: Long?, todayEpochDay: Long, currentBalance: Int): SpinOutcome {
        val segment = segmentAt(segmentIndex)
        val outcome = when {
            !canSpin(lastSpinEpochDay, todayEpochDay) ->
                SpinOutcome.AlreadySpun(nextSpinEpochDay = todayEpochDay + 1)
            segment == null -> SpinOutcome.InvalidSegment
            currentBalance >= TokenRewardRules.MAX_TOKEN_BALANCE -> SpinOutcome.BalanceLimitReached
            else -> {
                val balance = (currentBalance + segment.tokens).coerceAtMost(TokenRewardRules.MAX_TOKEN_BALANCE)
                SpinOutcome.Granted(
                    segmentIndex = segment.index,
                    tokens = balance - currentBalance,
                    balance = balance
                )
            }
        }
        return outcome
    }

    fun streakDay(streak: Int): Int = ((streak.coerceAtLeast(1) - 1) % DAYS_IN_CYCLE) + 1
}

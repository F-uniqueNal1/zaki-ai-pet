package app.zaki.pet.feature.game.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpinWheelRulesTest {

    @Test
    fun wheelHasEightPositiveSegments() {
        assertEquals(8, SpinWheelRules.segmentCount())
        assertEquals(8, SpinWheelRules.segments.size)
        assertEquals(listOf(5, 10, 15, 20, 10, 30, 15, 50), SpinWheelRules.segments.map { segment -> segment.tokens })
        SpinWheelRules.segments.forEachIndexed { index, segment ->
            assertEquals(index, segment.index)
            assertTrue(segment.tokens > 0)
        }
        assertNull(SpinWheelRules.segmentAt(-1))
        assertNull(SpinWheelRules.segmentAt(8))
        assertEquals(50, SpinWheelRules.segmentAt(7)?.tokens)
    }

    @Test
    fun canSpinOnlyWhenNotAlreadySpunToday() {
        assertTrue(SpinWheelRules.canSpin(lastSpinEpochDay = null, todayEpochDay = 100))
        assertTrue(SpinWheelRules.canSpin(lastSpinEpochDay = 99, todayEpochDay = 100))
        assertFalse(SpinWheelRules.canSpin(lastSpinEpochDay = 100, todayEpochDay = 100))
    }

    @Test
    fun resolveGrantsSegmentTokensAndUpdatesBalance() {
        assertEquals(
            SpinOutcome.Granted(segmentIndex = 0, tokens = 5, balance = 15),
            SpinWheelRules.resolve(segmentIndex = 0, lastSpinEpochDay = null, todayEpochDay = 100, currentBalance = 10)
        )
        assertEquals(
            SpinOutcome.Granted(segmentIndex = 7, tokens = 50, balance = 50),
            SpinWheelRules.resolve(segmentIndex = 7, lastSpinEpochDay = 98, todayEpochDay = 100, currentBalance = 0)
        )
    }

    @Test
    fun resolveRejectsSecondSpinOnSameDay() {
        assertEquals(
            SpinOutcome.AlreadySpun(nextSpinEpochDay = 101),
            SpinWheelRules.resolve(segmentIndex = 0, lastSpinEpochDay = 100, todayEpochDay = 100, currentBalance = 0)
        )
        assertEquals(
            SpinOutcome.AlreadySpun(nextSpinEpochDay = 101),
            SpinWheelRules.resolve(segmentIndex = 99, lastSpinEpochDay = 100, todayEpochDay = 100, currentBalance = 0)
        )
    }

    @Test
    fun resolveRejectsInvalidSegmentAndRespectsBalanceLimit() {
        assertEquals(
            SpinOutcome.InvalidSegment,
            SpinWheelRules.resolve(segmentIndex = 8, lastSpinEpochDay = null, todayEpochDay = 100, currentBalance = 0)
        )
        assertEquals(
            SpinOutcome.InvalidSegment,
            SpinWheelRules.resolve(segmentIndex = -1, lastSpinEpochDay = null, todayEpochDay = 100, currentBalance = 0)
        )
        assertEquals(
            SpinOutcome.BalanceLimitReached,
            SpinWheelRules.resolve(
                segmentIndex = 0,
                lastSpinEpochDay = null,
                todayEpochDay = 100,
                currentBalance = TokenRewardRules.MAX_TOKEN_BALANCE
            )
        )
        assertEquals(
            SpinOutcome.Granted(
                segmentIndex = 7,
                tokens = 10,
                balance = TokenRewardRules.MAX_TOKEN_BALANCE
            ),
            SpinWheelRules.resolve(
                segmentIndex = 7,
                lastSpinEpochDay = null,
                todayEpochDay = 100,
                currentBalance = TokenRewardRules.MAX_TOKEN_BALANCE - 10
            )
        )
    }

    @Test
    fun streakDayWrapsWithinSevenDayCycle() {
        assertEquals(1, SpinWheelRules.streakDay(1))
        assertEquals(7, SpinWheelRules.streakDay(7))
        assertEquals(1, SpinWheelRules.streakDay(8))
        assertEquals(7, SpinWheelRules.streakDay(14))
        assertEquals(1, SpinWheelRules.streakDay(15))
        assertEquals(1, SpinWheelRules.streakDay(0))
        assertEquals(1, SpinWheelRules.streakDay(-3))
    }
}

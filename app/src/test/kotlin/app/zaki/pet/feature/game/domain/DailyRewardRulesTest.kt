package app.zaki.pet.feature.game.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyRewardRulesTest {

    @Test
    fun rewardCycleFollowsSevenDaySchedule() {
        val expectedTokens = listOf(20, 25, 30, 35, 40, 45, 60)
        expectedTokens.forEachIndexed { index, tokens ->
            val reward = DailyRewardRules.rewardForStreak(index + 1)
            assertEquals(index + 1, reward.day)
            assertEquals(tokens, reward.tokens)
        }
        assertEquals(DailyReward(day = 1, tokens = 20), DailyRewardRules.rewardForStreak(8))
        assertEquals(DailyReward(day = 2, tokens = 25), DailyRewardRules.rewardForStreak(9))
        assertEquals(DailyReward(day = 1, tokens = 20), DailyRewardRules.rewardForStreak(0))
        assertEquals(DailyReward(day = 1, tokens = 20), DailyRewardRules.rewardForStreak(-3))
    }

    @Test
    fun firstEverClaimStartsAtDayOne() {
        val preview = DailyRewardRules.preview(
            lastClaimEpochDay = null,
            previousStreak = 0,
            todayEpochDay = 100
        )
        assertFalse(preview.alreadyClaimed)
        assertEquals(1, preview.nextStreak)
        assertEquals(DailyReward(day = 1, tokens = 20), preview.reward)
    }

    @Test
    fun sameDayClaimIsFlaggedAndKeepsStreak() {
        val preview = DailyRewardRules.preview(
            lastClaimEpochDay = 100,
            previousStreak = 3,
            todayEpochDay = 100
        )
        assertTrue(preview.alreadyClaimed)
        assertEquals(3, preview.nextStreak)
        assertEquals(DailyReward(day = 3, tokens = 30), preview.reward)
    }

    @Test
    fun consecutiveDayContinuesStreak() {
        val preview = DailyRewardRules.preview(
            lastClaimEpochDay = 99,
            previousStreak = 3,
            todayEpochDay = 100
        )
        assertFalse(preview.alreadyClaimed)
        assertEquals(4, preview.nextStreak)
        assertEquals(DailyReward(day = 4, tokens = 35), preview.reward)
    }

    @Test
    fun missedDayResetsStreak() {
        val preview = DailyRewardRules.preview(
            lastClaimEpochDay = 97,
            previousStreak = 5,
            todayEpochDay = 100
        )
        assertFalse(preview.alreadyClaimed)
        assertEquals(1, preview.nextStreak)
        assertEquals(DailyReward(day = 1, tokens = 20), preview.reward)
    }

    @Test
    fun weeklyCycleRestartsAfterDaySeven() {
        val preview = DailyRewardRules.preview(
            lastClaimEpochDay = 99,
            previousStreak = 7,
            todayEpochDay = 100
        )
        assertEquals(8, preview.nextStreak)
        assertEquals(DailyReward(day = 1, tokens = 20), preview.reward)
    }
}

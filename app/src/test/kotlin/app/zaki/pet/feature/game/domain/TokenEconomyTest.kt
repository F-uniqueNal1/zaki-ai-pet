package app.zaki.pet.feature.game.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenEconomyTest {

    @Test
    fun awardWithinDailyCapSucceedsInFull() {
        assertEquals(
            TokenAward.Granted(tokens = 20, capped = false),
            TokenRewardRules.award(TokenSource.MINI_GAME, 20, 0)
        )
        assertEquals(
            TokenAward.Granted(tokens = 30, capped = false),
            TokenRewardRules.award(TokenSource.MINI_GAME, 30, 30)
        )
    }

    @Test
    fun awardPartiallyCappedWhenNearLimit() {
        val award = TokenRewardRules.award(TokenSource.MINI_GAME, 30, 45)
        assertEquals(TokenAward.Granted(tokens = 15, capped = true), award)
        assertTrue((award as TokenAward.Granted).capped)
    }

    @Test
    fun capReachedReturnsCapReached() {
        assertEquals(TokenAward.CapReached(TokenSource.MINI_GAME), TokenRewardRules.award(TokenSource.MINI_GAME, 5, 60))
        assertEquals(TokenAward.CapReached(TokenSource.MINI_GAME), TokenRewardRules.award(TokenSource.MINI_GAME, 5, 90))
        assertEquals(TokenAward.CapReached(TokenSource.CHAT), TokenRewardRules.award(TokenSource.CHAT, 1, 10))
    }

    @Test
    fun chatMiniGameAndRiddleHaveSeparateCaps() {
        assertEquals(10, TokenSource.CHAT.dailyCap)
        assertEquals(60, TokenSource.MINI_GAME.dailyCap)
        assertEquals(40, TokenSource.RIDDLE.dailyCap)
        assertEquals(TokenAward.Granted(5, capped = false), TokenRewardRules.award(TokenSource.CHAT, 5, 2))
        val capped = TokenRewardRules.award(TokenSource.CHAT, 5, 9) as TokenAward.Granted
        assertEquals(1, capped.tokens)
        assertTrue(capped.capped)
        assertFalse((TokenRewardRules.award(TokenSource.CHAT, 3, 0) as TokenAward.Granted).capped)
        assertEquals(TokenAward.Granted(10, capped = false), TokenRewardRules.award(TokenSource.RIDDLE, 10, 30))
        assertEquals(TokenAward.CapReached(TokenSource.RIDDLE), TokenRewardRules.award(TokenSource.RIDDLE, 8, 40))
    }

    @Test
    fun nonPositiveRequestsAreRejected() {
        assertEquals(TokenAward.InvalidAmount, TokenRewardRules.award(TokenSource.MINI_GAME, 0, 0))
        assertEquals(TokenAward.InvalidAmount, TokenRewardRules.award(TokenSource.CHAT, -5, 0))
    }
}

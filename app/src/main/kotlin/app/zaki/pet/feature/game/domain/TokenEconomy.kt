package app.zaki.pet.feature.game.domain

enum class TokenSource(val dailyCap: Int) {
    CHAT(dailyCap = 10),
    MINI_GAME(dailyCap = 60),
    RIDDLE(dailyCap = 40)
}

sealed interface TokenAward {
    data class Granted(val tokens: Int, val capped: Boolean) : TokenAward
    data class CapReached(val source: TokenSource) : TokenAward
    data object BalanceLimitReached : TokenAward
    data object InvalidAmount : TokenAward
}

object TokenRewardRules {
    const val MAX_TOKEN_BALANCE = 999_999

    fun award(source: TokenSource, requestedAmount: Int, earnedToday: Int): TokenAward {
        if (requestedAmount <= 0) return TokenAward.InvalidAmount
        val remaining = (source.dailyCap - earnedToday.coerceAtLeast(0)).coerceAtLeast(0)
        return if (remaining == 0) {
            TokenAward.CapReached(source)
        } else {
            val granted = requestedAmount.coerceAtMost(remaining)
            TokenAward.Granted(tokens = granted, capped = granted < requestedAmount)
        }
    }
}

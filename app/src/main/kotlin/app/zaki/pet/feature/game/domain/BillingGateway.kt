package app.zaki.pet.feature.game.domain

enum class BillingMode {
    PREVIEW,
    PLAY_BILLING
}

enum class BillingFailure {
    NOT_AVAILABLE,
    PRODUCT_NOT_FOUND,
    STORE_ERROR,
    TIMEOUT
}

sealed interface PurchaseOutcome {
    data class Success(val pack: TokenPack) : PurchaseOutcome
    data object Cancelled : PurchaseOutcome
    data object Pending : PurchaseOutcome
    data class Unavailable(val failure: BillingFailure) : PurchaseOutcome
}

interface BillingGateway {
    val mode: BillingMode

    suspend fun purchase(pack: TokenPack): PurchaseOutcome
}

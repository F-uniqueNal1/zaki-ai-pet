package app.zaki.pet.feature.game.data.billing

import app.zaki.pet.feature.game.domain.BillingGateway
import app.zaki.pet.feature.game.domain.BillingMode
import app.zaki.pet.feature.game.domain.PurchaseOutcome
import app.zaki.pet.feature.game.domain.TokenPack
import javax.inject.Inject

/**
 * Zero-budget Free Preview / Debug Mode. Every token pack succeeds immediately at $0 so
 * the complete shop purchase flow can be exercised before a Play developer account exists.
 */
class PreviewBillingGateway @Inject constructor() : BillingGateway {
    override val mode: BillingMode = BillingMode.PREVIEW

    override suspend fun purchase(pack: TokenPack): PurchaseOutcome = PurchaseOutcome.Success(pack)
}

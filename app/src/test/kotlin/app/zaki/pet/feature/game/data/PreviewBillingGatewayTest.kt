package app.zaki.pet.feature.game.data

import app.zaki.pet.BuildConfig
import app.zaki.pet.feature.game.data.billing.PlayBillingGateway
import app.zaki.pet.feature.game.data.billing.PreviewBillingGateway
import app.zaki.pet.feature.game.domain.BillingMode
import app.zaki.pet.feature.game.domain.PurchaseOutcome
import app.zaki.pet.feature.game.domain.ShopCatalog
import javax.inject.Provider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Test

class PreviewBillingGatewayTest {

    @Test
    fun previewGatewaySucceedsForEveryTokenPackAtZeroCost() = runTest {
        val gateway = PreviewBillingGateway()
        assertEquals(BillingMode.PREVIEW, gateway.mode)
        ShopCatalog.tokenPacks.forEach { pack ->
            assertEquals(PurchaseOutcome.Success(pack), gateway.purchase(pack))
        }
    }

    @Test
    fun defaultBuildProvidesPreviewGatewayWithoutTouchingPlayBilling() {
        assertFalse(BuildConfig.ENABLE_PLAY_BILLING)
        val preview = PreviewBillingGateway()
        val playProvider = Provider<PlayBillingGateway> {
            error("PlayBillingGateway must not be created while Play billing is disabled")
        }

        val provided = GameModule.provideBillingGateway(preview, playProvider)

        assertSame(preview, provided)
    }
}

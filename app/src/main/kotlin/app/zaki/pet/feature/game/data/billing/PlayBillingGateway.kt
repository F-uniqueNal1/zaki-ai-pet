package app.zaki.pet.feature.game.data.billing

import android.content.Context
import app.zaki.pet.feature.game.domain.BillingFailure
import app.zaki.pet.feature.game.domain.BillingGateway
import app.zaki.pet.feature.game.domain.BillingMode
import app.zaki.pet.feature.game.domain.PurchaseOutcome
import app.zaki.pet.feature.game.domain.TokenPack
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

private const val BILLING_TIMEOUT_MILLIS = 120_000L

/**
 * Google Play Billing implementation, compiled behind the `ENABLE_PLAY_BILLING` BuildConfig
 * flag. Inactive while the app ships in Free Preview Mode.
 *
 * Before enabling in production:
 * 1. Create the three in-app products (`ShopCatalog.tokenPacks` product IDs) in Play Console.
 * 2. Verify purchase tokens server-side (Cloudflare Worker) before granting tokens.
 * 3. Run a license-tester purchase flow on an internal testing track.
 */
class PlayBillingGateway @Inject constructor(
    @ApplicationContext private val context: Context,
    private val activityProvider: BillingActivityProvider
) : BillingGateway {

    override val mode: BillingMode = BillingMode.PLAY_BILLING

    @Volatile
    private var billingClient: BillingClient? = null

    @Volatile
    private var pendingUpdate: CompletableDeferred<PurchaseUpdate>? = null

    private val purchasesUpdatedListener = PurchasesUpdatedListener { result, purchases ->
        pendingUpdate?.complete(PurchaseUpdate(responseCode = result.responseCode, purchases = purchases.orEmpty()))
    }

    @Suppress("ReturnCount")
    override suspend fun purchase(pack: TokenPack): PurchaseOutcome {
        val client = ensureConnected()
            ?: return PurchaseOutcome.Unavailable(BillingFailure.NOT_AVAILABLE)
        val details = queryProductDetails(client, pack.productId)
            ?: return PurchaseOutcome.Unavailable(BillingFailure.PRODUCT_NOT_FOUND)
        val activity = activityProvider.current()
            ?: return PurchaseOutcome.Unavailable(BillingFailure.NOT_AVAILABLE)

        val offerToken = details.oneTimePurchaseOfferDetails?.offerToken
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (offerToken != null) {
            productParamsBuilder.setOfferToken(offerToken)
        }
        val productParams = productParamsBuilder.build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()

        val update = CompletableDeferred<PurchaseUpdate>()
        pendingUpdate = update
        val launchResult = client.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            pendingUpdate = null
            return PurchaseOutcome.Unavailable(BillingFailure.STORE_ERROR)
        }
        val received = withTimeoutOrNull(BILLING_TIMEOUT_MILLIS) { update.await() }
        pendingUpdate = null
        if (received == null) {
            return PurchaseOutcome.Unavailable(BillingFailure.TIMEOUT)
        }
        return completePurchase(client, pack, received)
    }

    private suspend fun ensureConnected(): BillingClient? {
        val existing = billingClient
        if (existing != null && existing.isReady) {
            return existing
        }
        val client = existing ?: BillingClient.newBuilder(context)
            .setListener(purchasesUpdatedListener)
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .build()
            .also { created -> billingClient = created }
        return suspendCancellableCoroutine { continuation ->
            client.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (!continuation.isActive) return
                    val connected = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                    continuation.resume(if (connected) client else null)
                }

                override fun onBillingServiceDisconnected() {
                    // The next purchase call reconnects lazily through startConnection.
                }
            })
        }
    }

    private suspend fun queryProductDetails(client: BillingClient, productId: String): ProductDetails? {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            )
            .build()
        return suspendCancellableCoroutine { continuation ->
            client.queryProductDetailsAsync(params) { result, queryResult ->
                val details = if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryResult.productDetailsList.firstOrNull { product -> product.productId == productId }
                } else {
                    null
                }
                if (continuation.isActive) {
                    continuation.resume(details)
                }
            }
        }
    }

    @Suppress("ReturnCount")
    private suspend fun completePurchase(
        client: BillingClient,
        pack: TokenPack,
        update: PurchaseUpdate
    ): PurchaseOutcome {
        if (update.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
            return PurchaseOutcome.Cancelled
        }
        if (update.responseCode != BillingClient.BillingResponseCode.OK) {
            return PurchaseOutcome.Unavailable(BillingFailure.STORE_ERROR)
        }
        val matching = update.purchases.filter { purchase -> pack.productId in purchase.products }
        val purchased = matching.firstOrNull { purchase ->
            purchase.purchaseState == Purchase.PurchaseState.PURCHASED
        }
        if (purchased != null) {
            return consumePurchase(client, pack, purchased)
        }
        val pending = matching.any { purchase -> purchase.purchaseState == Purchase.PurchaseState.PENDING }
        return if (pending) {
            PurchaseOutcome.Pending
        } else {
            PurchaseOutcome.Unavailable(BillingFailure.STORE_ERROR)
        }
    }

    private suspend fun consumePurchase(client: BillingClient, pack: TokenPack, purchase: Purchase): PurchaseOutcome {
        val params = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        val responseCode = suspendCancellableCoroutine { continuation ->
            client.consumeAsync(params) { result, _ ->
                if (continuation.isActive) {
                    continuation.resume(result.responseCode)
                }
            }
        }
        return if (responseCode == BillingClient.BillingResponseCode.OK) {
            PurchaseOutcome.Success(pack)
        } else {
            PurchaseOutcome.Unavailable(BillingFailure.STORE_ERROR)
        }
    }

    private data class PurchaseUpdate(val responseCode: Int, val purchases: List<Purchase>)
}

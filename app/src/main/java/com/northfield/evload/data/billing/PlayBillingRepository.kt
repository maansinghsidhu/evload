package com.northfield.evload.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BillingSku(
    val productId: String,
    val isSubscription: Boolean,
    val fallbackPrice: String,
) {
    MONTHLY("evload_pro_monthly", true, "$5.99/mo"),
    YEARLY("evload_pro_yearly", true, "$39.99/yr"),
    LIFETIME("evload_pro_lifetime", false, "$74.99"),
}

data class BillingUiState(
    val hasPlayEntitlement: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val isBillingAvailable: Boolean = false,
    val formattedPrices: Map<BillingSku, String> = BillingSku.entries.associateWith { it.fallbackPrice },
    val statusMessage: String? = null,
)

class PlayBillingRepository(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val productDetailsBySku = mutableMapOf<BillingSku, ProductDetails>()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchases(purchases.orEmpty())
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase cancelled") }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = "Store notice (${billingResult.responseCode})")
                }
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enableAutoServiceReconnection()
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            queryAllProducts()
            refreshPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(isBillingAvailable = true) }
                            queryAllProducts()
                            refreshPurchases()
                        } else {
                            _state.update { it.copy(isBillingAvailable = false) }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isBillingAvailable = false) }
                    }
                },
            )
        }
    }

    fun refreshPurchases() {
        if (!billingClient.isReady) {
            connectAndRefresh()
            return
        }
        val accumulated = mutableListOf<Purchase>()

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                accumulated.addAll(subsPurchases)
            }
            val inAppParams = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    accumulated.addAll(inAppPurchases)
                }
                handlePurchases(accumulated)
            }
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            connectAndRefresh()
            _state.update { it.copy(statusMessage = "Play Store unavailable offline") }
            return
        }
        refreshPurchases()
        _state.update { it.copy(statusMessage = "Checked Google Play purchases") }
    }

    fun launchPurchase(activity: Activity, sku: BillingSku) {
        val details = productDetailsBySku[sku]
        if (!billingClient.isReady || details == null) {
            connectAndRefresh()
            _state.update {
                it.copy(statusMessage = "Play Store catalog offline; use Settings Pro Preview for testing")
            }
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (sku.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    private fun queryAllProducts() {
        queryByType(
            BillingClient.ProductType.SUBS,
            listOf(BillingSku.MONTHLY, BillingSku.YEARLY),
        )
        queryByType(
            BillingClient.ProductType.INAPP,
            listOf(BillingSku.LIFETIME),
        )
    }

    private fun queryByType(productType: String, skus: List<BillingSku>) {
        val products = skus.map { sku ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(sku.productId)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()
        billingClient.queryProductDetailsAsync(params) { billingResult, queryResult ->
            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) return@queryProductDetailsAsync
            val updatedPrices = _state.value.formattedPrices.toMutableMap()
            queryResult.productDetailsList.forEach { details ->
                val sku = BillingSku.entries.firstOrNull { it.productId == details.productId } ?: return@forEach
                productDetailsBySku[sku] = details
                val priceText = if (sku.isSubscription) {
                    details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                } else {
                    details.oneTimePurchaseOfferDetails?.formattedPrice
                }
                if (!priceText.isNullOrBlank()) {
                    updatedPrices[sku] = priceText
                }
            }
            _state.update { it.copy(formattedPrices = updatedPrices) }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        val validIds = BillingSku.entries.map { it.productId }.toSet()
        var entitled = false
        var pending = false

        purchases.forEach { purchase ->
            if (purchase.products.none { it in validIds }) return@forEach
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    entitled = true
                    if (!purchase.isAcknowledged) {
                        acknowledgePurchase(purchase)
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pending = true
                }
            }
        }

        _state.update {
            it.copy(
                hasPlayEntitlement = entitled,
                hasPendingPurchase = pending,
                statusMessage = if (pending && !entitled) {
                    "Purchase pending approval in Google Play"
                } else {
                    it.statusMessage
                },
            )
        }
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        scope.launch {
            billingClient.acknowledgePurchase(params) { result ->
                if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                    _state.update {
                        it.copy(statusMessage = "Play purchase acknowledgement pending retry")
                    }
                }
            }
        }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }
}

package studio.daily.moonjero.core.billing.repository

import android.app.Activity
import android.content.Context
import android.util.Log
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
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.queryPurchasesAsync
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.billing.model.PurchaseState
import studio.daily.moonjero.core.billing.util.BillingConstants
import studio.daily.moonjero.core.user.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BillingRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userRepository: UserRepository
) : PurchasesUpdatedListener {

    private var billingClient: BillingClient

    private val _purchaseState = MutableStateFlow<PurchaseState>(PurchaseState.Idle)
    val purchaseState: StateFlow<PurchaseState> = _purchaseState.asStateFlow()

    private val _products = MutableStateFlow<List<ProductDetails>>(emptyList())
    val products: StateFlow<List<ProductDetails>> = _products.asStateFlow()


    init {
        billingClient = BillingClient.newBuilder(context)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .build()

        connectToGooglePlay()
    }

    private fun connectToGooglePlay() {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProducts()
                }
            }

            override fun onBillingServiceDisconnected() {
                connectToGooglePlay()
            }
        })
    }

    fun queryProducts() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingConstants.CREDIT_10)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingConstants.CREDIT_30)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingConstants.CREDIT_50)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingConstants.CREDIT_100)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                _products.value = queryProductDetailsResult.productDetailsList
            }
        }
    }

    fun purchaseProduct(activity: Activity, productDetails: ProductDetails) {
        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .build()
        )

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        billingClient.launchBillingFlow(activity, billingFlowParams)
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                handlePurchase(purchase)
            }
        } else if (billingResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
            _purchaseState.value = PurchaseState.Cancelled
        } else {
            _purchaseState.value = PurchaseState.Error(billingResult.debugMessage)
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        Log.d(TAG, "Handling purchase: ${purchase.orderId}")

        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            // acknowledged 여부와 상관없이 처리
            Log.d(TAG, "Purchase in PURCHASED state, processing...")
            CoroutineScope(Dispatchers.IO).launch {
                acknowledgePurchase(purchase)
            }
        }
    }

    private suspend fun acknowledgePurchase(purchase: Purchase) {
        try {
            val productId = purchase.products.firstOrNull() ?: run {
                Log.e(TAG, "No product ID found in purchase")
                _purchaseState.value = PurchaseState.Error("Invalid product")
                return
            }

            // 1. 중복 처리 확인
            val isProcessed = userRepository.isPurchaseTokenProcessed(purchase.purchaseToken)

            if (isProcessed) {
                Log.d(TAG, "Purchase already processed (credits already granted), just consuming...")
                // 크레딧은 이미 지급되었으므로 consume만 수행
                val creditAmount = when (productId) {
                    BillingConstants.CREDIT_10 -> 10
                    BillingConstants.CREDIT_30 -> 30
                    BillingConstants.CREDIT_50 -> 50
                    BillingConstants.CREDIT_100 -> 100
                    else -> 0
                }
                consumePurchase(purchase, creditAmount)
                return
            }

            // 2. 제품 ID에 따른 크레딧 수량 결정
            val creditAmount = when (productId) {
                BillingConstants.CREDIT_10 -> 10
                BillingConstants.CREDIT_30 -> 30
                BillingConstants.CREDIT_50 -> 50
                BillingConstants.CREDIT_100 -> 100
                else -> {
                    Log.e(TAG, "Unknown product: $productId")
                    _purchaseState.value = PurchaseState.Error("Unknown product: $productId")
                    return
                }
            }

            // 3. Firestore에 크레딧 지급
            val creditResult = userRepository.increaseCredit(creditAmount)
            if (creditResult.isFailure) {
                Log.e(TAG, "Failed to increase credit: ${creditResult.exceptionOrNull()?.message}")
                _purchaseState.value = PurchaseState.Error("크레딧 지급 실패")
                return
            }

            // 4. 구매 기록 저장
            val historyResult = userRepository.saveCreditPurchaseHistory(
                productId = productId,
                purchaseToken = purchase.purchaseToken,
                creditAmount = creditAmount
            )
            if (historyResult.isFailure) {
                Log.e(TAG, "Failed to save purchase history: ${historyResult.exceptionOrNull()?.message}")
            }

            Log.d(TAG, "Credits granted: $creditAmount. Now consuming purchase...")

            // 5. Consume 처리
            consumePurchase(purchase, creditAmount)

        } catch (e: Exception) {
            Log.e(TAG, "Error in acknowledgePurchase", e)
            _purchaseState.value = PurchaseState.Error(e.message ?: "Unknown error")
        }
    }

    private fun consumePurchase(purchase: Purchase, creditAmount: Int, retryCount: Int = 0) {
        if (!billingClient.isReady) {
            Log.w(TAG, "Billing client not ready, reconnecting...")
            connectToGooglePlay()

            // 연결 후 재시도
            CoroutineScope(Dispatchers.IO).launch {
                kotlinx.coroutines.delay(2000)
                if (billingClient.isReady) {
                    consumePurchase(purchase, creditAmount, retryCount)
                } else {
                    _purchaseState.value = PurchaseState.Error("결제 서버 연결 실패")
                }
            }
            return
        }

        val consumeParams = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        Log.d(TAG, "Attempting to consume purchase (attempt ${retryCount + 1})")

        billingClient.consumeAsync(consumeParams) { billingResult, purchaseToken ->
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    Log.d(TAG, "Purchase consumed successfully. Credits granted: $creditAmount")
                    _purchaseState.value = PurchaseState.Success(purchase)
                }
                BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
                BillingClient.BillingResponseCode.ERROR -> {
                    Log.e(TAG, "Failed to consume purchase: ${billingResult.debugMessage}")

                    // 최대 3번 재시도
                    if (retryCount < 3) {
                        Log.d(TAG, "Retrying consume...")
                        // 1초 후 재시도
                        CoroutineScope(Dispatchers.IO).launch {
                            kotlinx.coroutines.delay(1000L * (retryCount + 1))
                            consumePurchase(purchase, creditAmount, retryCount + 1)
                        }
                    } else {
                        Log.e(TAG, "Max retry count reached for consume")
                        _purchaseState.value = PurchaseState.Error("구매 처리 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.")
                    }
                }
                else -> {
                    Log.e(TAG, "Consume failed with code: ${billingResult.responseCode}, message: ${billingResult.debugMessage}")
                    _purchaseState.value = PurchaseState.Error(billingResult.debugMessage)
                }
            }
        }
    }

    suspend fun queryPurchases() {
        Log.d(TAG, "Querying existing purchases...")

        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        val purchasesResult = billingClient.queryPurchasesAsync(params)

        Log.d(TAG, "Query purchases result: ${purchasesResult.billingResult.responseCode}")

        if (purchasesResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            Log.d(TAG, "Found ${purchasesResult.purchasesList.size} purchases")
            purchasesResult.purchasesList.forEach { purchase ->
                Log.d(TAG, "Purchase state: ${purchase.purchaseState}, Acknowledged: ${purchase.isAcknowledged}")
                Log.d(TAG, "Products: ${purchase.products}")

                // PURCHASED 상태인 모든 구매 처리 (acknowledged 여부 무관)
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    handlePurchase(purchase)
                }
            }
        }
    }

    companion object {
        private const val TAG = "BillingRepository"
    }
}
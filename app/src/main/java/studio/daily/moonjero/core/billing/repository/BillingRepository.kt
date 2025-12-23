package studio.daily.moonjero.core.billing.repository

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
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
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import studio.daily.moonjero.core.billing.model.CurrentSubscription
import studio.daily.moonjero.core.billing.model.PurchaseState
import studio.daily.moonjero.core.billing.util.BillingConstants
import studio.daily.moonjero.core.network.auth.repository.FirebaseAuthRepository
import studio.daily.moonjero.core.user.repository.UserRepository
import java.util.Date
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
                    .enablePrepaidPlans()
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
        val inAppProductList = listOf(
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
                .build()
        )

        val subscriptionProductList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingConstants.SUBSCRIPTION_LITE)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingConstants.SUBSCRIPTION_PLUS)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingConstants.SUBSCRIPTION_PRO)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        )

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(inAppProductList)
            .build()

        billingClient.queryProductDetailsAsync(inAppParams) { billingResult, inAppProducts ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val subParams = QueryProductDetailsParams.newBuilder()
                    .setProductList(subscriptionProductList)
                    .build()

                billingClient.queryProductDetailsAsync(subParams) { subsResult, subscriptionProducts ->
                    if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _products.value =
                            inAppProducts.productDetailsList + subscriptionProducts.productDetailsList
                    } else {
                        _products.value = inAppProducts.productDetailsList
                    }
                }
            }
        }
    }

    fun purchaseProduct(activity: Activity, productDetails: ProductDetails) {
        val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)

        if (productDetails.productType == BillingClient.ProductType.SUBS) {
            productDetails.subscriptionOfferDetails?.firstOrNull()?.let { offer ->
                productDetailsParamsBuilder.setOfferToken(offer.offerToken)
            }
        }

        val productDetailsParamsList = listOf(productDetailsParamsBuilder.build())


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

            val productId = purchase.products.firstOrNull() ?: return
            CoroutineScope(Dispatchers.IO).launch {
                val isSubscription =
                    productId == "lite" || productId == "plus" || productId == "pro"
                if (isSubscription) {
                    handleSubscriptionPurchase(purchase)
                } else {
                    acknowledgePurchase(purchase)
                }
            }
        }
    }

    private suspend fun handleSubscriptionPurchase(purchase: Purchase) {
        try {
            val productId = purchase.products.firstOrNull() ?: run {
                Log.e(TAG, "No product ID found in subscription purchase")
                _purchaseState.value = PurchaseState.Error("Invalid subscription product")
                return
            }

            // 1. Firestore에 구매 토큰 저장 (백엔드가 userId를 찾을 수 있도록)
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser == null) {
                Log.e(TAG, "User not logged in")
                _purchaseState.value = PurchaseState.Error("로그인이 필요합니다")
                return
            }

            try {
                val purchaseData = hashMapOf(
                    "userId" to currentUser.uid,
                    "email" to currentUser.email,
                    "productId" to productId,
                    "purchaseToken" to purchase.purchaseToken,
                    "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )

                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("subscription_purchases")
                    .add(purchaseData)
                    .await()

                Log.d(TAG, "✅ Saved purchase token to Firestore for backend processing")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save purchase token: ${e.message}", e)
                _purchaseState.value = PurchaseState.Error("구매 정보 저장 실패")
                return
            }

            // 2. Acknowledge 처리 (Google Play에 확인 전송)
            if (!purchase.isAcknowledged) {
                acknowledgeSubscription(purchase)
            } else {
                Log.d(TAG, "Subscription already acknowledged")
                _purchaseState.value = PurchaseState.Success(purchase)
            }

            // 3. 백엔드가 Pub/Sub을 통해 크레딧을 지급할 것임
            Log.d(TAG, "⏳ Waiting for backend to process subscription via Pub/Sub...")

        } catch (e: Exception) {
            Log.e(TAG, "Error in handleSubscriptionPurchase", e)
            _purchaseState.value = PurchaseState.Error(e.message ?: "Unknown error")
        }
    }

    private fun acknowledgeSubscription(purchase: Purchase) {
        if (purchase.isAcknowledged) {
            Log.d(TAG, "Subscription already acknowledged")
            _purchaseState.value = PurchaseState.Success(purchase)
            return
        }

        if (!billingClient.isReady) {
            Log.w(TAG, "Billing client not ready for acknowledge")
            _purchaseState.value = PurchaseState.Error("결제 서버 연결 실패")
            return
        }

        val acknowledgeParams = com.android.billingclient.api.AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        billingClient.acknowledgePurchase(acknowledgeParams) { billingResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                Log.d(TAG, "✅ Subscription acknowledged successfully")
                Log.d(TAG, "⏳ Backend will process subscription and grant credits via Pub/Sub")
                _purchaseState.value = PurchaseState.Success(purchase)
            } else {
                Log.e(TAG, "Failed to acknowledge subscription: ${billingResult.debugMessage}")
                _purchaseState.value = PurchaseState.Error(billingResult.debugMessage)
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
                Log.d(
                    TAG,
                    "Purchase already processed (credits already granted), just consuming..."
                )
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
                Log.e(
                    TAG,
                    "Failed to save purchase history: ${historyResult.exceptionOrNull()?.message}"
                )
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
                        _purchaseState.value =
                            PurchaseState.Error("구매 처리 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.")
                    }
                }

                else -> {
                    Log.e(
                        TAG,
                        "Consume failed with code: ${billingResult.responseCode}, message: ${billingResult.debugMessage}"
                    )
                    _purchaseState.value = PurchaseState.Error(billingResult.debugMessage)
                }
            }
        }
    }

    suspend fun queryPurchases() {
        Log.d(TAG, "Querying existing purchases...")

        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        val inAppResult = billingClient.queryPurchasesAsync(inAppParams)

        if (inAppResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            Log.d(TAG, "Found ${inAppResult.purchasesList.size} purchases")
            inAppResult.purchasesList.forEach { purchase ->
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    handlePurchase(purchase)
                }
            }
        }

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        val subsResult = billingClient.queryPurchasesAsync(subsParams)
        if (subsResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            Log.d(TAG, "Found ${subsResult.purchasesList.size} subscriptions")
            subsResult.purchasesList.forEach { purchase ->
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    handlePurchase(purchase)
                }
            }
        }
    }

    /**
     * 현재 구독의 purchaseToken 조회
     */
    suspend fun getCurrentSubscription(): CurrentSubscription? {
        return withContext(Dispatchers.IO) {
            try {
                val subParams = QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()

                val subsResult = billingClient.queryPurchasesAsync(subParams)
                if (subsResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    val activePurchase = subsResult.purchasesList.firstOrNull {
                        it.purchaseState == Purchase.PurchaseState.PURCHASED
                    }

                    if(activePurchase != null) {
                        val productId = activePurchase.products.firstOrNull() ?: return@withContext null

                        CurrentSubscription(
                            purchaseToken = activePurchase.purchaseToken,
                            productId = productId
                        )
                    } else {
                        null
                    }
                } else {
                    null
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to get current subscription token", e)
                null
            }
        }
    }

    /**
     * 구독 업그레이드 / 다운그레이드
     */
    suspend fun changeSubscription(
        activity: Activity,
        newProductDetails: ProductDetails
    ) {
        val currentSubscription = getCurrentSubscription()

        if (currentSubscription == null) {
            Log.w(TAG, "⚠️ No active subscription found, purchasing new subscription")
            purchaseProduct(activity, newProductDetails)
            return
        }

        Log.d(TAG, "🔄 Changing subscription: ${currentSubscription.productId} → ${newProductDetails.productId}")

        purchaseProductWithReplacement(
            activity = activity,
            newProductDetails = newProductDetails,
            oldPurchaseToken = currentSubscription.purchaseToken,
            oldProductId = currentSubscription.productId
        )
    }

    /**
     * 기존 구독 교체하고 새 구독 구매
     */
    private fun purchaseProductWithReplacement(
        activity: Activity,
        newProductDetails: ProductDetails,
        oldPurchaseToken: String,
        oldProductId: String,
    ) {

        val isUpgrade = getTierLevel(newProductDetails.productId) > getTierLevel(oldProductId)

        val replacementMode = if (isUpgrade) {
            BillingFlowParams.SubscriptionUpdateParams.ReplacementMode.WITH_TIME_PRORATION
        } else {
            BillingFlowParams.SubscriptionUpdateParams.ReplacementMode.DEFERRED
        }

        val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(newProductDetails)

        if(isUpgrade) {
            val replacementParams = BillingFlowParams.ProductDetailsParams
                .SubscriptionProductReplacementParams.newBuilder()
                .setOldProductId(oldProductId)
                .setReplacementMode(replacementMode)
                .build()
            productDetailsParamsBuilder.setSubscriptionProductReplacementParams(replacementParams)
        }

        if(newProductDetails.productType == BillingClient.ProductType.SUBS) {
            newProductDetails.subscriptionOfferDetails?.firstOrNull()?.let { offer ->
                productDetailsParamsBuilder.setOfferToken(offer.offerToken)
            }
        }

        val productDetailsParamsList = listOf(productDetailsParamsBuilder.build())
        val subscriptionUpdateParamsBuilder = BillingFlowParams.SubscriptionUpdateParams.newBuilder()
            .setOldPurchaseToken(oldPurchaseToken)

        if(!isUpgrade) {
            subscriptionUpdateParamsBuilder.setSubscriptionReplacementMode(
                BillingFlowParams.SubscriptionUpdateParams.ReplacementMode.DEFERRED
            )
        }

        val subscriptionUpdateParams = subscriptionUpdateParamsBuilder.build()

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .setSubscriptionUpdateParams(subscriptionUpdateParams)
            .build()

        Log.d(TAG, "🚀 Launching billing flow")
        Log.d(TAG, "🔄 $oldProductId → ${newProductDetails.productId}")

        val result = billingClient.launchBillingFlow(activity, billingFlowParams)

        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            Log.e(TAG, "❌ Failed: ${result.debugMessage}")
            _purchaseState.value = PurchaseState.Error(result.debugMessage)
        }
    }

    private fun getTierLevel(productId: String): Int {
        return when (productId) {
            BillingConstants.SUBSCRIPTION_LITE, "lite" -> 1
            BillingConstants.SUBSCRIPTION_PLUS, "plus" -> 2
            BillingConstants.SUBSCRIPTION_PRO, "pro" -> 3
            else -> 0
        }
    }

    companion object {
        private const val TAG = "BillingRepository"
    }
}
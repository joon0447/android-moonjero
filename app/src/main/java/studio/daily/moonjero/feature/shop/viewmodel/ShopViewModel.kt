package studio.daily.moonjero.feature.shop.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.compose
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.billing.model.PurchaseState
import studio.daily.moonjero.core.billing.repository.BillingRepository
import studio.daily.moonjero.core.billing.util.BillingConstants
import studio.daily.moonjero.core.user.model.ActiveSubscription
import studio.daily.moonjero.core.user.repository.UserRepository
import studio.daily.moonjero.feature.shop.model.MembershipTier
import studio.daily.moonjero.feature.shop.model.ShopTab
import studio.daily.moonjero.feature.shop.model.ShopUiState
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val billingRepository: BillingRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShopUiState(selectedTab = ShopTab.SUBSCRIBE))
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    private val _currentSubscription = MutableStateFlow<ActiveSubscription?>(null)
    val currentSubscription: StateFlow<ActiveSubscription?> = _currentSubscription.asStateFlow()

    val products = billingRepository.products
    val purchaseState = billingRepository.purchaseState

    init {
        loadProducts()
        observePurchaseState()
        checkUnprocessedPurchases()
    }

    fun onTabSelected(tab: ShopTab) {
        _uiState.update { currentState ->
            currentState.copy(selectedTab = tab)
        }
    }

    private fun loadProducts() {
        viewModelScope.launch {
            billingRepository.queryProducts()
        }
    }

    private fun checkUnprocessedPurchases() {
        viewModelScope.launch {
            // 약간의 딜레이 후 체크 (Billing 연결 대기)
            delay(2000)
            billingRepository.queryPurchases()
        }
    }
    private fun observePurchaseState() {
        viewModelScope.launch {
            billingRepository.purchaseState.collect { state ->
                when(state) {
                    is PurchaseState.Success -> {

                    }
                    is PurchaseState.Error -> {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = state.message
                        )
                    }
                    is PurchaseState.Cancelled -> {
                        _uiState.value = _uiState.value.copy(

                        )
                    }
                    else -> {}
                }
            }
        }
    }

    private fun handlePurchaseSuccess(purchase: Purchase) {
        viewModelScope.launch {
            val productId = purchase.products.firstOrNull()

            _uiState.value = _uiState.value.copy(
                successMessage = "구매가 완료되었습니다!"
            )
        }
    }

    fun purchaseProduct(activity: Activity, productDetails: ProductDetails) {
        billingRepository.purchaseProduct(activity, productDetails)
    }

    fun purchaseSubscription(activity: Activity, tier: MembershipTier) {
        viewModelScope.launch {
            val products = billingRepository.products.value

            val subscriptionProduct = when (tier) {
                MembershipTier.LITE -> products.find {
                    it.productId == BillingConstants.SUBSCRIPTION_LITE
                }
                MembershipTier.PLUS -> products.find {
                    it.productId == BillingConstants.SUBSCRIPTION_PLUS
                }
                MembershipTier.PRO -> products.find {
                    it.productId == BillingConstants.SUBSCRIPTION_PRO
                }
            }

            if(subscriptionProduct != null) {
                billingRepository.purchaseProduct(activity, subscriptionProduct)
            } else {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "구독 상품을 찾을 수 없습니다."
                )
            }
        }
    }

    /**
     * 구독 업그레이드 / 다운그레이드
     */
    fun changeSubscription(activity: Activity, tier: MembershipTier) {
        viewModelScope.launch {
            val newProduct = when (tier) {
                MembershipTier.LITE -> products.value.find { it.productId == BillingConstants.SUBSCRIPTION_LITE }
                MembershipTier.PLUS -> products.value.find { it.productId == BillingConstants.SUBSCRIPTION_PLUS }
                MembershipTier.PRO -> products.value.find { it.productId == BillingConstants.SUBSCRIPTION_PRO }
            }

            if(newProduct != null) {
                billingRepository.changeSubscription(activity, newProduct)
            } else {
                Log.e("ShopViewModel", "Product not found for tier: $tier")
            }
        }
    }

    /**
     * 현재 구독 정보 조회
     */
    fun getCurrentSubscription() {
        viewModelScope.launch {
            val activeSub = userRepository.getActiveSubscription()
            _currentSubscription.value = activeSub
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}
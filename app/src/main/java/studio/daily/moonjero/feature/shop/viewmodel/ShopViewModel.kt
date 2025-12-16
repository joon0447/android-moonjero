package studio.daily.moonjero.feature.shop.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.compose
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.billing.model.PurchaseState
import studio.daily.moonjero.core.billing.repository.BillingRepository
import studio.daily.moonjero.feature.shop.model.ShopTab
import studio.daily.moonjero.feature.shop.model.ShopUiState
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val billingRepository: BillingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShopUiState(selectedTab = ShopTab.SUBSCRIBE))
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    val products = billingRepository.products
    val purchaseState = billingRepository.purchaseState

    init {
        loadProducts()
        observePurchaseState()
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

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}
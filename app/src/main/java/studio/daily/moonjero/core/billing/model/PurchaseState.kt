package studio.daily.moonjero.core.billing.model

import com.android.billingclient.api.Purchase

sealed class PurchaseState {
    data object Idle : PurchaseState()
    data object Cancelled : PurchaseState()
    data class Success(val purchase: Purchase) : PurchaseState()
    data class Error(val message: String) : PurchaseState()
}
package studio.daily.moonjero.core.user.model

import com.google.firebase.Timestamp

data class ActiveSubscription(
    val tier: String,
    val productId: String,
    val expiryDate: Timestamp?
)

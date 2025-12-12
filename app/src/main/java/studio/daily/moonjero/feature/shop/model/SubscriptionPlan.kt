package studio.daily.moonjero.feature.shop.model

data class SubscriptionPlan(
    val tier: MembershipTier,
    val title: String,
    val price: String,
    val features: List<String>,
)

enum class MembershipTier {
    LITE,
    PLUS,
    PRO
}
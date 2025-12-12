package studio.daily.moonjero.feature.shop.model

data class ShopUiState(
    val selectedTab: ShopTab
)

enum class ShopTab {
    SUBSCRIBE,
    CREDIT
}

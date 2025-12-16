package studio.daily.moonjero.feature.shop.model

data class ShopUiState(
    val selectedTab: ShopTab,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

enum class ShopTab {
    SUBSCRIBE,
    CREDIT
}

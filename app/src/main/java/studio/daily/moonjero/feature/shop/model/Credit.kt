package studio.daily.moonjero.feature.shop.model

data class Credit(
    val credit: Int,
    val price: Int,
    val onClick: () -> Unit
)

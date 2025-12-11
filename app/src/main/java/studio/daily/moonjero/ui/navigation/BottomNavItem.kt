package studio.daily.moonjero.ui.navigation

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector
import studio.daily.moonjero.R

enum class BottomNavItem(
    val route: String,
    val title: String,
    @DrawableRes val icon: Int
) {
    HOME("home", "홈", R.drawable.home_icon),
    RECORD("record", "보관함", R.drawable.clipboard_icon),
    SHOP("shop", "상점", R.drawable.shop_icon)
}
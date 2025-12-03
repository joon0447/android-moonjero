package studio.daily.moonjero.feature.mypage.model

data class MyPageUiState(
    val userEmail: String = "",
    val credit: Int = 0,
    val isLoggedOut: Boolean = false
)
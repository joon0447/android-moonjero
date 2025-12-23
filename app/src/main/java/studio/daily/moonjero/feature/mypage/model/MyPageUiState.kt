package studio.daily.moonjero.feature.mypage.model

data class MyPageUiState(
    val userEmail: String = "",
    val credit: Int = 0,
    val membership: String = "free",
    val isLoggedOut: Boolean = false,
    val isAccountDeleted: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)
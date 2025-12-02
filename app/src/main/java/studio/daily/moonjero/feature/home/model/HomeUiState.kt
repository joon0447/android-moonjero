package studio.daily.moonjero.feature.home.model

data class HomeUiState(
    val userEmail: String = "",
    val isLoggedIn: Boolean = false,
    val credit: Int = 0
)

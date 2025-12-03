package studio.daily.moonjero.feature.home.model

data class HomeUiState(
    val userEmail: String = "",
    val isLoggedIn: Boolean = false,
    val credit: Int = 0,
    val selectedFile: FileInfo? = null,
    val error: String? = null
)

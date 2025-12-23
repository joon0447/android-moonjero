package studio.daily.moonjero.feature.email.model

data class EmailUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isEmailValid: Boolean = false,
    val shouldNavigateToSignUp: Boolean = false,
    val shouldNavigateToHome: Boolean = false,
    val shouldTestAccount: Boolean = false
)
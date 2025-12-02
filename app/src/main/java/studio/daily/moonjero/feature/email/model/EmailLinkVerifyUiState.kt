package studio.daily.moonjero.feature.email.model

data class EmailLinkVerifyUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val uid: String? = null,
    val shouldNavigateToTerms: Boolean = false,
    val shouldNavigateToHome: Boolean = false
)

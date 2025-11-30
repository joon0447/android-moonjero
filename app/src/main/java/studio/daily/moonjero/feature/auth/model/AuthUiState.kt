package studio.daily.moonjero.feature.auth.model

data class AuthUiState(
    val isLoading: Boolean = false,
    val firebaseIdToken: String? = null,
    val errorMessage: String? = null,
    val isRegistered: Boolean? = null,
    val uid: String? = null,
    val shouldNavigateToSignUp: Boolean = false,
    val shouldNavigateToHome: Boolean = false
)

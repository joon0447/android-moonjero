package studio.daily.moonjero.feature.email.model

data class EmailLinkSendUiState(
    val isLoading: Boolean = false,
    val email: String = "",
    val emailSent: Boolean = false,
    val errorMessage: String? = null
)
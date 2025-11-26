package studio.daily.moonjero.feature.onboarding.model

data class OnboardingState(
    val isLoading: Boolean = false,
    val firebaseIdToken: String? = null,
    val errorMessage: String? = null,
    val isRegistered: Boolean? = null,
    val uid: String? = null,
    val shouldNavigateToSignUp: Boolean = false
)

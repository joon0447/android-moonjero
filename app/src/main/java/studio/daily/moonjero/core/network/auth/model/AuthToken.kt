package studio.daily.moonjero.core.network.auth.model

data class AuthToken(
    val firebaseIdToken: String,
    val uid: String,
    val email: String?
)
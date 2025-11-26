package studio.daily.moonjero.core.network

data class LoginResponse(
    val isRegistered: Boolean,
    val uid: String
)
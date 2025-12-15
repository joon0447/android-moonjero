package studio.daily.moonjero.core.network.auth.model.login

import androidx.annotation.Keep

@Keep
data class LoginRequest(
    val uid: String
)
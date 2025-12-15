package studio.daily.moonjero.core.network.auth.model.email

import androidx.annotation.Keep

@Keep
data class CheckEmailRequest(
    val email: String
)
package studio.daily.moonjero.core.network.auth.model.login

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class LoginResponse(

    @SerializedName("registered")
    val isRegistered: Boolean,

    @SerializedName("uid")
    val uid: String
)
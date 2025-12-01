package studio.daily.moonjero.core.network.auth.model.login

import com.google.gson.annotations.SerializedName

data class LoginResponse(

    @SerializedName("registered")
    val isRegistered: Boolean,

    @SerializedName("uid")
    val uid: String
)
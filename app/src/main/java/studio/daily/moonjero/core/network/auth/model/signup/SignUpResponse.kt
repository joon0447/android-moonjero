package studio.daily.moonjero.core.network.auth.model.signup

import com.google.gson.annotations.SerializedName

data class SignUpResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("uid")
    val uid: String? = null
)
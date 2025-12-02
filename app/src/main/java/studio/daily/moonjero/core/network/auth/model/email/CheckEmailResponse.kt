package studio.daily.moonjero.core.network.auth.model.email

import com.google.gson.annotations.SerializedName

data class CheckEmailResponse(
    @SerializedName("registered")
    val isRegistered: Boolean,

    @SerializedName("uid")
    val uid: String?,
)
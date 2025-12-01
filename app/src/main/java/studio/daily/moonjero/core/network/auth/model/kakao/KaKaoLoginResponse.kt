package studio.daily.moonjero.core.network.auth.model.kakao

import com.google.gson.annotations.SerializedName

data class KaKaoLoginResponse(
    @SerializedName("customToken")
    val customToken: String,

    @SerializedName("isRegistered")
    val isRegistered: Boolean
)

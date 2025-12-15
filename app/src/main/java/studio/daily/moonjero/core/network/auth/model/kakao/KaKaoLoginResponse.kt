package studio.daily.moonjero.core.network.auth.model.kakao

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class KaKaoLoginResponse(
    @SerializedName("customToken")
    val customToken: String,

    @SerializedName("isRegistered")
    val isRegistered: Boolean
)

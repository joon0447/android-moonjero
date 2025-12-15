package studio.daily.moonjero.core.network.auth.model.kakao

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class KakaoLoginRequest(
    @SerializedName("kakaoId")
    val kakaoId: Long,

    @SerializedName("accessToken")
    val accessToken: String,

    @SerializedName("email")
    val email: String?
)
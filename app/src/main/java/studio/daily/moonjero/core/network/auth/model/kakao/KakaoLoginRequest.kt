package studio.daily.moonjero.core.network.auth.model.kakao

import com.google.gson.annotations.SerializedName

data class KakaoLoginRequest(
    @SerializedName("kakaoId")
    val kakaoId: Long,

    @SerializedName("accessToken")
    val accessToken: String,

    @SerializedName("email")
    val email: String?
)
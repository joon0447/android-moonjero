package studio.daily.moonjero.core.network.auth.model

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
@Keep
enum class AuthProvider(val value: String) {
    @SerializedName("google")
    GOOGLE("google"),

    @SerializedName("kakao")
    KAKAO("kakao"),

    @SerializedName("naver")
    NAVER("naver"),

    @SerializedName("email")
    EMAIL("email");

    companion object {
        fun fromString(value: String): AuthProvider? {
            return entries.find { it.value.equals(value, ignoreCase = true) }
        }
    }
}
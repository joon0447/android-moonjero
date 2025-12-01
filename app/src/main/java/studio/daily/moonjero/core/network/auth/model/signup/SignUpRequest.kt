package studio.daily.moonjero.core.network.auth.model.signup

import com.google.gson.annotations.SerializedName
import studio.daily.moonjero.core.network.auth.model.AuthProvider

data class SignUpRequest(
    @SerializedName("uid")
    val uid: String,

    @SerializedName("termsAgreed")
    val termsAgreed: Boolean,

    @SerializedName("privacyPolicyAgreed")
    val privacyPolicyAgreed: Boolean,

    @SerializedName("provider")
    val provider: AuthProvider
)
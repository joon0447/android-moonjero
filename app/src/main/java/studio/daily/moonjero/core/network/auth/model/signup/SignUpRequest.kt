package studio.daily.moonjero.core.network.auth.model.signup

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import studio.daily.moonjero.core.network.auth.model.AuthProvider
@Keep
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
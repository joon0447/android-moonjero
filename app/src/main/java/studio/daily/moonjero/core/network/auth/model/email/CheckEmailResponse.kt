package studio.daily.moonjero.core.network.auth.model.email

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class CheckEmailResponse(
    @SerializedName("registered")
    val isRegistered: Boolean,

    @SerializedName("uid")
    val uid: String?,
)
package studio.daily.moonjero.core.network.text.model

import com.google.gson.annotations.SerializedName

data class TextApiResponse<T> (
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: T? = null,

    @SerializedName("error")
    val error: ErrorDetail? = null
)

data class ErrorDetail(
    @SerializedName("code")
    val code: String,

    @SerializedName("message")
    val message: String
)
package studio.daily.moonjero.core.network.quiz.dto.common

import com.google.gson.annotations.SerializedName

data class ErrorDetail(
    @SerializedName("code")
    val code: String,

    @SerializedName("message")
    val message: String
)

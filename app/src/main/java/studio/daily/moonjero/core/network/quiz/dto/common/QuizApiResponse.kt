package studio.daily.moonjero.core.network.quiz.dto.common

import com.google.gson.annotations.SerializedName

data class QuizApiResponse<T>(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("data")
    val data: T? = null,
    @SerializedName("error")
    val error: ErrorDetail? = null
)
package studio.daily.moonjero.core.network.quiz.dto.essay

import com.google.gson.annotations.SerializedName

data class EssayResponse(
    @SerializedName("questions")
    val questions: List<EssayQuestion>,
    @SerializedName("generatedAt")
    val generatedAt: String,
    @SerializedName("totalQuestions")
    val totalQuestions: Int
)

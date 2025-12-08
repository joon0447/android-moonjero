package studio.daily.moonjero.core.network.quiz.dto.ox

import com.google.gson.annotations.SerializedName

data class OxQuizResponse(
    @SerializedName("questions")
    val questions: List<OxQuestion>,
    @SerializedName("generatedAt")
    val generatedAt: String,
    @SerializedName("totalQuestions")
    val totalQuestions: Int
)

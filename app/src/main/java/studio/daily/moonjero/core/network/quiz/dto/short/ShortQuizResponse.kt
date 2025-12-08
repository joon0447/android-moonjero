package studio.daily.moonjero.core.network.quiz.dto.short

import com.google.gson.annotations.SerializedName

data class ShortQuizResponse(
    @SerializedName("questions")
    val questions: List<ShortQuestion>,
    @SerializedName("generatedAt")
    val generatedAt: String,
    @SerializedName("totalQuestions")
    val totalQuestions: Int
)

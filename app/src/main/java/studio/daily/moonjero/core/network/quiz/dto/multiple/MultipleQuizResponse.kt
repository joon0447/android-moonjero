package studio.daily.moonjero.core.network.quiz.dto.multiple

import com.google.gson.annotations.SerializedName


data class MultipleQuizResponse(
    @SerializedName("questions")
    val questions: List<MultipleQuizQuestion>,

    @SerializedName("generatedAt")
    val generatedAt: String,

    @SerializedName("totalQuestions")
    val totalQuestions: Int
)

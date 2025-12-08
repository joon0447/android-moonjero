package studio.daily.moonjero.core.network.quiz.dto.common

import com.google.gson.annotations.SerializedName

data class QuizRequest(
    @SerializedName("text")
    val text: String,

    @SerializedName("difficulty")
    val difficulty: String,

    @SerializedName("maxQuestions")
    val maxQuestions: Int
)

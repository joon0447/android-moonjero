package studio.daily.moonjero.core.network.quiz.dto.multiple

import com.google.gson.annotations.SerializedName

data class MultipleQuizQuestion(
    @SerializedName("question")
    val question: String,

    @SerializedName("options")
    val options: List<String>,

    @SerializedName("answer")
    val answer: Int,

    @SerializedName("explanation")
    val explanation: String
)

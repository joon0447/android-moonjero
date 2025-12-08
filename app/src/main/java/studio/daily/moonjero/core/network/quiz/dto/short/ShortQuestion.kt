package studio.daily.moonjero.core.network.quiz.dto.short

import com.google.gson.annotations.SerializedName

data class ShortQuestion(
    @SerializedName("question")
    val question: String,
    @SerializedName("answer")
    val answer: String,
    @SerializedName("explanation")
    val explanation: String
)

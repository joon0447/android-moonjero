package studio.daily.moonjero.core.network.quiz.dto.ox

import com.google.gson.annotations.SerializedName

data class OxQuestion(
    @SerializedName("question")
    val question: String,
    @SerializedName("answer")
    val answer: Boolean,
    @SerializedName("explanation")
    val explanation: String
)

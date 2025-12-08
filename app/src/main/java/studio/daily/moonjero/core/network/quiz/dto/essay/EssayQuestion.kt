package studio.daily.moonjero.core.network.quiz.dto.essay

import com.google.gson.annotations.SerializedName

data class EssayQuestion(
    @SerializedName("question")
    val question: String,
    @SerializedName("answer")
    val answer: String,
    @SerializedName("explanation")
    val explanation: String,
    @SerializedName("keywords")
    val keywords: List<String>
)

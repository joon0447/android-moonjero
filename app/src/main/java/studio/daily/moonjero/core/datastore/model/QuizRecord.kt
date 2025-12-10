package studio.daily.moonjero.core.datastore.model

import kotlinx.serialization.Serializable

@Serializable
data class QuizRecord(
    val id: String,
    val questionType: String,
    val difficulty: String,
    val questionCount: Int,
    val quizDataJson: String,
    val createdAt: Long,
    val fileName: String? = null,
    val pageCount: Int? = 0
)

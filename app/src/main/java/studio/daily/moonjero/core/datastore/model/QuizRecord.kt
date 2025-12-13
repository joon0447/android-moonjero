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
) {
    fun toMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "id" to id,
            "questionType" to questionType,
            "difficulty" to difficulty,
            "questionCount" to questionCount,
            "quizDataJson" to quizDataJson,
            "createdAt" to createdAt,
            "pageCount" to (pageCount ?: 0)
        )

        fileName?.let { map["fileName"] = it }

        return map
    }

    companion object {
        // Firestore Map에서 객체로 변환
        fun fromMap(map: Map<String, Any>): QuizRecord {
            return QuizRecord(
                id = map["id"] as? String ?: "",
                questionType = map["questionType"] as? String ?: "",
                difficulty = map["difficulty"] as? String ?: "",
                questionCount = (map["questionCount"] as? Number)?.toInt() ?: 0,
                quizDataJson = map["quizDataJson"] as? String ?: "",
                createdAt = (map["createdAt"] as? Number)?.toLong() ?: 0L,
                fileName = map["fileName"] as? String,
                pageCount = (map["pageCount"] as? Number)?.toInt() ?: 0
            )
        }
    }
}


package studio.daily.moonjero.core.datastore.model

import kotlinx.serialization.Serializable

@Serializable
data class ExtractionRecord(
    val id: String,
    val fileName: String,
    val fileSize: Long,
    val extractedText: String,
    val extractedAt: Long,
    val pageCount: Int
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "fileName" to fileName,
        "fileSize" to fileSize,
        "extractedText" to extractedText,
        "extractedAt" to extractedAt,
        "pageCount" to pageCount
    )

    companion object {
        fun fromMap(map: Map<String, Any>): ExtractionRecord {
            return ExtractionRecord(
                id = map["id"] as? String ?: "",
                fileName = map["fileName"] as? String ?: "",
                fileSize = (map["fileSize"] as? Number)?.toLong() ?: 0L,
                extractedText = map["extractedText"] as? String ?: "",
                extractedAt = (map["extractedAt"] as? Number)?.toLong() ?: 0L,
                pageCount = (map["pageCount"] as? Number)?.toInt() ?: 0
            )
        }
    }
}

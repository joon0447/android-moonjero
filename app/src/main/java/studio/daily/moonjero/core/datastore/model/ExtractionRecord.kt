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
)

package studio.daily.moonjero.core.network.text.repository

import studio.daily.moonjero.core.network.text.model.TextExtractionResponse
import java.io.File


interface TextExtractionRepository {

    suspend fun extractTextFromFile(file: File, mimeType: String): Result<TextExtractionResponse>
}
package studio.daily.moonjero.core.network.text.repository

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import studio.daily.moonjero.core.network.text.model.TextExtractionResponse
import studio.daily.moonjero.core.network.text.service.TextExtractionApi
import java.io.File
import javax.inject.Inject

class TextExtractionRepositoryImpl @Inject constructor(
    private val textExtractionApi: TextExtractionApi
) : TextExtractionRepository {

    override suspend fun extractTextFromFile(
        file: File,
        mimeType: String
    ): Result<TextExtractionResponse> {
        return try {
            val requestFile = file.asRequestBody(mimeType.toMediaTypeOrNull())
            val filePart = MultipartBody.Part.createFormData("file", file.name, requestFile)

            val response = textExtractionApi.extractText(filePart)

            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(
                    Exception(response.error?.message ?: "텍스트 추출에 실패했습니다.")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
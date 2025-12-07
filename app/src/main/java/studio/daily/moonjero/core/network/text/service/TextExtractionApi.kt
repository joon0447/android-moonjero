package studio.daily.moonjero.core.network.text.service

import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import studio.daily.moonjero.core.network.text.model.TextApiResponse
import studio.daily.moonjero.core.network.text.model.TextExtractionResponse

interface TextExtractionApi {

    @Multipart
    @POST("api/text")
    suspend fun extractText(
        @Part file: MultipartBody.Part
    ): TextApiResponse<TextExtractionResponse>
}
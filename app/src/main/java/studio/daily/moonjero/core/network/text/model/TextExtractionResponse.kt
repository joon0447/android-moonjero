package studio.daily.moonjero.core.network.text.model

import com.google.gson.annotations.SerializedName

data class TextExtractionResponse(
    @SerializedName("text")
    val text: String,

    @SerializedName("extractedAt")
    val extractedAt: String
)
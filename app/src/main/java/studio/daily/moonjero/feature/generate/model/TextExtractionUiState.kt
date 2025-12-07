package studio.daily.moonjero.feature.generate.model

data class TextExtractionUiState(
    val extractedText: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

package studio.daily.moonjero.feature.generate.model

import studio.daily.moonjero.feature.home.model.FileInfo

data class QuizGenerateUiState(
    val fileInfo: FileInfo? = null,
    val isGenerating: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

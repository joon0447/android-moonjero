package studio.daily.moonjero.feature.generate.model

import studio.daily.moonjero.core.constants.Constants
import studio.daily.moonjero.feature.home.model.FileInfo

data class QuizGenerateUiState(
    val fileInfo: FileInfo? = null,
    val isGenerating: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val generateGuide: Boolean = false,
    val currentPage: Int = 0,
    val questionType: String = Constants.QuizConstants.DEFAULT_QUESTION_TYPE,
    val difficulty: String = Constants.QuizConstants.DEFAULT_DIFFICULTY,
    val maxQuestion: Int = Constants.QuizConstants.DEFAULT_MAX_QUESTION,
    val isAdBoostUsed: Boolean = false
)

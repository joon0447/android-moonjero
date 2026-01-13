package studio.daily.moonjero.feature.record.model

import studio.daily.moonjero.core.constants.Constants
import studio.daily.moonjero.core.datastore.model.ExtractionRecord

data class RecordQuizGenerateUiState(
    val record: ExtractionRecord? = null,
    val error: String? = null,
    val currentPage: Int = 0,
    val questionType: String = Constants.QuizConstants.DEFAULT_QUESTION_TYPE,
    val difficulty: String = Constants.QuizConstants.DEFAULT_DIFFICULTY,
    val maxQuestion: Int = Constants.QuizConstants.DEFAULT_MAX_QUESTION,
    val isGenerating: Boolean = false,
    val isSuccess: Boolean = false,
    val showGenerateGuide: Boolean = false,
    val isAdBoostUsed: Boolean = false
)
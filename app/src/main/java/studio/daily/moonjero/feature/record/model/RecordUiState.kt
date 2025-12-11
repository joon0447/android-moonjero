package studio.daily.moonjero.feature.record.model

import studio.daily.moonjero.core.datastore.model.ExtractionRecord
import studio.daily.moonjero.core.datastore.model.QuizRecord

data class RecordUiState(
    val selectedTab: RecordTab = RecordTab.FILE,
    val fileRecords: List<ExtractionRecord> = emptyList(),
    val quizRecords: List<QuizRecord> = emptyList(),
    val showDialog: Boolean = false,
    val recordToDelete: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

enum class RecordTab {
    FILE,
    QUIZ
}

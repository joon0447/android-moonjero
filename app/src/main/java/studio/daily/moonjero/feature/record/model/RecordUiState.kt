package studio.daily.moonjero.feature.record.model

import studio.daily.moonjero.core.datastore.model.ExtractionRecord

data class RecordUiState(
    val selectedTab: RecordTab = RecordTab.FILE,
    val fileRecords: List<ExtractionRecord> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

enum class RecordTab {
    FILE,
    QUIZ
}

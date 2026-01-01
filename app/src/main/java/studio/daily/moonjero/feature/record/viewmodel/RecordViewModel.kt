package studio.daily.moonjero.feature.record.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.datastore.ExtractionRecordDataStore
import studio.daily.moonjero.core.datastore.QuizRecordDataStore
import studio.daily.moonjero.core.datastore.model.QuizRecord
import studio.daily.moonjero.core.user.repository.UserRepository
import studio.daily.moonjero.feature.record.model.RecordTab
import studio.daily.moonjero.feature.record.model.RecordUiState
import javax.inject.Inject

@HiltViewModel
class RecordViewModel @Inject constructor(
    private val extractionRecordDataStore: ExtractionRecordDataStore,
    private val quizRecordDataStore: QuizRecordDataStore,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecordUiState())
    val uiState: StateFlow<RecordUiState> = _uiState.asStateFlow()

    val userCredit: StateFlow<Int> = userRepository.getUserCredit()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    init {
        loadFileRecords()
        loadQuizRecords()
    }

    fun selectTab(tab: RecordTab) {
        _uiState.update { it.copy(selectedTab = tab) }

        when (tab) {
            RecordTab.FILE -> loadFileRecords()
            RecordTab.QUIZ -> loadQuizRecords()
        }
    }

    private fun loadFileRecords() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                extractionRecordDataStore.extractionRecords.collect { records ->
                    _uiState.update {
                        it.copy(
                            fileRecords = records.sortedByDescending { record -> record.extractedAt },
                            isLoading = false,
                            error = null
                        )
                    }
                    Log.d("RecordViewModel", "Loaded ${records.size} file records")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "파일 기록을 불러오는데 실패했습니다."
                    )
                }
            }
        }
    }

    private fun loadQuizRecords() {
        viewModelScope.launch {
            quizRecordDataStore.quizRecords.collect { records ->
                _uiState.update { it.copy(quizRecords = records) }
            }
        }
    }

    fun deleteFileRecord(id: String) {
        viewModelScope.launch {
            try {
                extractionRecordDataStore.deleteRecordById(id)
                Log.d("RecordViewModel", "Deleted record: $id")
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "삭제에 실패했습니다.")
                }
                Log.e("RecordViewModel", "Failed to delete record", e)
            }
        }
    }

    fun showDeleteDialog(recordId: String) {
        _uiState.update {
            it.copy(
                showDialog =  true,
                recordToDelete = recordId
            )
        }
    }

    fun hideDeleteDialog() {
        _uiState.update {
            it.copy(
                showDialog = false,
                recordToDelete = null
            )
        }
    }

    fun clearAllFileRecords() {
        viewModelScope.launch {
            try {
                extractionRecordDataStore.clearAllRecords()
                Log.d("RecordViewModel", "Cleared all records")
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "삭제에 실패했습니다: ${e.message}")
                }
                Log.e("RecordViewModel", "Failed to clear records", e)
            }
        }
    }

    fun deleteQuizRecord(id: String) {
        viewModelScope.launch {
            try{
                quizRecordDataStore.deleteRecordById(id)
                Log.d("RecordViewModel", "Delete quiz: $id")
            }catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "삭제에 실패했습니다.")
                }
                Log.e("RecordViewModel", "Failed to delete quiz", e)
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
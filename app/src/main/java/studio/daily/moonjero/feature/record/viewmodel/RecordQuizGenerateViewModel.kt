package studio.daily.moonjero.feature.record.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.admob.AdManager
import studio.daily.moonjero.core.datastore.ExtractionRecordDataStore
import studio.daily.moonjero.core.network.quiz.repository.QuizRepository
import studio.daily.moonjero.core.user.UserRepository
import studio.daily.moonjero.feature.record.model.RecordQuizGenerateUiState
import javax.inject.Inject

@HiltViewModel
class RecordQuizGenerateViewModel @Inject constructor(
    private val quizRepository: QuizRepository,
    private val userRepository: UserRepository,
    private val adManager: AdManager,
    private val extractionRecordDataStore: ExtractionRecordDataStore
): ViewModel() {

    private val _uiState = MutableStateFlow(RecordQuizGenerateUiState())
    val uiState: StateFlow<RecordQuizGenerateUiState> = _uiState.asStateFlow()

    fun loadRecordInfo(recordId: String) {
        viewModelScope.launch {
            try {
                val record = extractionRecordDataStore.getRecordById(recordId)
                if(record != null) {
                    _uiState.update { it.copy(record = record, error = null) }
                } else {
                    _uiState.update { it.copy(error = "파일을 찾을 수 없습니다.") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "파일 정보를 불러올 수 없습니다: ${e.message}") }
            }
        }
    }
    fun previousPage() {
        _uiState.update {
            if(it.currentPage > 0) {
                it.copy(currentPage = it.currentPage - 1)
            } else {
                it
            }
        }
    }

    fun nextPage() {
        _uiState.update {
            if(it.currentPage < 2) {
                it.copy(currentPage = it.currentPage + 1)
            } else {
                it
            }
        }
    }
}
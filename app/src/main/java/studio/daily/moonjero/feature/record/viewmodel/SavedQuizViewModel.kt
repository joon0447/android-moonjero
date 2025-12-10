package studio.daily.moonjero.feature.record.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.datastore.QuizRecordDataStore
import studio.daily.moonjero.core.datastore.model.QuizRecord
import javax.inject.Inject

@HiltViewModel
class SavedQuizViewModel @Inject constructor(
    private val quizRecordDataStore: QuizRecordDataStore
) : ViewModel() {
    private val _quizRecord = MutableStateFlow<QuizRecord?>(null)
    val quizRecord: StateFlow<QuizRecord?> = _quizRecord.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error  = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadQuizRecord(quizId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val record = quizRecordDataStore.getRecordById(quizId)
                if (record != null) {
                    _quizRecord.value = record
                    Log.d("SavedQuizViewModel", "Quiz record loaded: $quizId")
                } else {
                    _error.value = "퀴즈를 찾을 수 없습니다"
                    Log.e("SavedQuizViewModel", "Quiz record not found: $quizId")
                }
            } catch (e: Exception) {
                _error.value = "퀴즈를 불러올 수 없습니다"
                Log.e("SavedQuizViewModel", "Failed to load quiz record", e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
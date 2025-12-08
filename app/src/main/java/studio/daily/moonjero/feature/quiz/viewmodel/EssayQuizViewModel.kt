package studio.daily.moonjero.feature.quiz.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import studio.daily.moonjero.core.network.quiz.dto.essay.EssayQuestion
import studio.daily.moonjero.core.network.quiz.dto.essay.EssayResponse
import studio.daily.moonjero.feature.quiz.model.EssayQuizUiState
import javax.inject.Inject

@HiltViewModel
class EssayQuizViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(EssayQuizUiState())
    val uiState: StateFlow<EssayQuizUiState> = _uiState.asStateFlow()

    private val _quizData = MutableStateFlow<EssayResponse?>(null)
    val quizData: StateFlow<EssayResponse?> = _quizData.asStateFlow()

    fun setQuizData(data: EssayResponse) {
        _quizData.value = data
    }

    fun updateAnswer(answer: String) {
        _uiState.update { it.copy(userAnswer = answer) }
    }

    fun checkAnswer() {
        val currentQuestion = _quizData.value?.questions?.getOrNull(_uiState.value.currentQuestionIndex)

        if(currentQuestion != null) {
            _uiState.update {
                it.copy(
                    isAnswerChecked = true,
                    answeredQuestions = it.answeredQuestions + it.currentQuestionIndex
                )
            }
        }
    }

    fun nextQuestion() {
        val nextIndex = _uiState.value.currentQuestionIndex + 1
        if (nextIndex < (_quizData.value?.questions?.size ?: 0)) {
            _uiState.update {
                it.copy(
                    currentQuestionIndex = nextIndex,
                    userAnswer = "",
                    isAnswerChecked = false
                )
            }
        }
    }

    fun previousQuestion() {
        val prevIndex = _uiState.value.currentQuestionIndex - 1
        if (prevIndex >= 0) {
            _uiState.update {
                it.copy(
                    currentQuestionIndex = prevIndex,
                    userAnswer = "",
                    isAnswerChecked = false
                )
            }
        }
    }

    fun isLastQuestion(): Boolean {
        return _uiState.value.currentQuestionIndex == (_quizData.value?.questions?.size ?: 0) - 1
    }

    fun getTotalQuestions(): Int {
        return _quizData.value?.questions?.size ?: 0
    }

    fun getCurrentQuestion(): EssayQuestion? {
        val question = _quizData.value?.questions?.getOrNull(_uiState.value.currentQuestionIndex)
        Log.d("EssayQuizViewModel", "getCurrentQuestion: currentIndex=${_uiState.value.currentQuestionIndex}, question=$question")
        return question
    }
}
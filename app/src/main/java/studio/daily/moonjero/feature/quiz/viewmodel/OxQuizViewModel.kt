package studio.daily.moonjero.feature.quiz.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuestion
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuizResponse
import studio.daily.moonjero.feature.quiz.model.OxQuizUiState
import javax.inject.Inject

@HiltViewModel
class OxQuizViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(OxQuizUiState())
    val uiState: StateFlow<OxQuizUiState> = _uiState.asStateFlow()

    private val _quizData = MutableStateFlow<OxQuizResponse?>(null)
    val quizData: StateFlow<OxQuizResponse?> = _quizData.asStateFlow()

    fun setQuizData(data: OxQuizResponse) {
        _quizData.value = data
    }

    fun selectAnswer(answer: Boolean) {
        _uiState.update { it.copy(selectedAnswer = answer) }
    }

    fun checkAnswer() {
        val currentQuestion =
            _quizData.value?.questions?.getOrNull(_uiState.value.currentQuestionIndex)
        val selectedAnswer = _uiState.value.selectedAnswer

        if (currentQuestion != null && selectedAnswer != null) {
            val isCorrect = selectedAnswer == currentQuestion.answer
            _uiState.update {
                it.copy(
                    isAnswerChecked = true,
                    isCorrect = isCorrect,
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
                    selectedAnswer = null,
                    isAnswerChecked = false,
                    isCorrect = false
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
                    selectedAnswer = null,
                    isAnswerChecked = false,
                    isCorrect = false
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

    fun getCurrentQuestion(): OxQuestion? {
        val question = _quizData.value?.questions?.getOrNull(_uiState.value.currentQuestionIndex)
        return question
    }
}
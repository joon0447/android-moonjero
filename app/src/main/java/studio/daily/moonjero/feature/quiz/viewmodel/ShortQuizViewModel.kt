package studio.daily.moonjero.feature.quiz.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import studio.daily.moonjero.core.network.quiz.dto.short.ShortQuestion
import studio.daily.moonjero.core.network.quiz.dto.short.ShortQuizResponse
import studio.daily.moonjero.feature.quiz.model.ShortQuizUiState
import javax.inject.Inject

@HiltViewModel
class ShortQuizViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(ShortQuizUiState())
    val uiState: StateFlow<ShortQuizUiState> = _uiState.asStateFlow()

    private val _quizData = MutableStateFlow<ShortQuizResponse?>(null)
    val quizData: StateFlow<ShortQuizResponse?> = _quizData.asStateFlow()

    fun setQuizData(data: ShortQuizResponse) {
        _quizData.value = data
    }

    fun updateAnswer(answer: String) {
        _uiState.update { it.copy(userAnswer = answer) }
    }

    fun checkAnswer() {
        val currentQuestion =
            _quizData.value?.questions?.getOrNull(_uiState.value.currentQuestionIndex)
        val userAnswer = _uiState.value.userAnswer.trim()

        if (currentQuestion != null) {
            val isCorrect = userAnswer.equals(currentQuestion.answer.trim(), ignoreCase = true)

            _uiState.update {
                it.copy(
                    isAnswerChecked = true,
                    isCorrect = isCorrect,
                    answeredQuestion = it.answeredQuestion + it.currentQuestionIndex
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
                    userAnswer = "",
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

    fun getCurrentQuestion(): ShortQuestion? {
        val question = _quizData.value?.questions?.getOrNull(_uiState.value.currentQuestionIndex)
        return question
    }
}
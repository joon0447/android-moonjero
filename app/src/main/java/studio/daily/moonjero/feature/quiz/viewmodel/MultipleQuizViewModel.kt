package studio.daily.moonjero.feature.quiz.viewmodel

import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizQuestion
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizResponse
import studio.daily.moonjero.feature.quiz.model.MultipleQuizUiState
import javax.inject.Inject

@HiltViewModel
class MultipleQuizViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(MultipleQuizUiState())
    val uiState: StateFlow<MultipleQuizUiState> = _uiState.asStateFlow()

    private val _quizData = MutableStateFlow<MultipleQuizResponse?>(null)
    val quizData: StateFlow<MultipleQuizResponse?> = _quizData.asStateFlow()

    fun setQuizData(data: MultipleQuizResponse) {
        _quizData.value = data
        Log.d("MultipleQuizViewModel", "setQuizData called: ${data.questions.size} questions")
        Log.d("MultipleQuizViewModel", "quizData is now: $quizData")
    }

    fun selectAnswer(answerIndex: Int) {
        _uiState.update { it.copy(selectedAnswer = answerIndex) }
    }

    fun checkAnswer() {
        val currentQuestion = _quizData.value?.questions?.getOrNull(_uiState.value.currentQuestionIndex)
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

    fun getCurrentQuestion(): MultipleQuizQuestion? {
        val question = _quizData.value?.questions?.getOrNull(_uiState.value.currentQuestionIndex)
        Log.d("MultipleQuizViewModel", "getCurrentQuestion: currentIndex=${_uiState.value.currentQuestionIndex}, question=$question")
        return question
    }
}


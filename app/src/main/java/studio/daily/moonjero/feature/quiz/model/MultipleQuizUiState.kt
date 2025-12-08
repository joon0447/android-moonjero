package studio.daily.moonjero.feature.quiz.model

data class MultipleQuizUiState(
    val currentQuestionIndex: Int = 0,
    val selectedAnswer: Int? = null,
    val isAnswerChecked: Boolean = false,
    val isCorrect: Boolean = false,
    val answeredQuestions: Set<Int> = emptySet()
)
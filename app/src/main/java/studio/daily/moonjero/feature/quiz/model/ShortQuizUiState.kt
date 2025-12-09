package studio.daily.moonjero.feature.quiz.model

data class ShortQuizUiState(
    val currentQuestionIndex: Int = 0,
    val userAnswer: String = "",
    val isAnswerChecked: Boolean = false,
    val isCorrect: Boolean = false,
    val answeredQuestion: Set<Int> = emptySet()
)

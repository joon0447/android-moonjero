package studio.daily.moonjero.feature.quiz.model

data class EssayQuizUiState(
    val currentQuestionIndex: Int = 0,
    val userAnswer: String = "",
    val isAnswerChecked: Boolean = false,
    val answeredQuestions: Set<Int> = emptySet()
)

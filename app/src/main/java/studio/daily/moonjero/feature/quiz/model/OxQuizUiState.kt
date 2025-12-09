package studio.daily.moonjero.feature.quiz.model

data class OxQuizUiState(
    val currentQuestionIndex: Int = 0,
    val selectedAnswer: Boolean? = null,
    val isAnswerChecked: Boolean = false,
    val isCorrect: Boolean = false,
    val answeredQuestions: Set<Int> = emptySet()
)

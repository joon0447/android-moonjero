package studio.daily.moonjero.feature.quiz.view.component.button

import androidx.compose.runtime.Composable

@Composable
fun ShortQuizBottomBar(
    isAnswerChecked: Boolean,
    userAnswer: String,
    isLastQuestion: Boolean,
    isFirstQuestion: Boolean,
    onCheckAnswer: () -> Unit,
    onNext: () -> Unit,
    onComplete: () -> Unit,
    onPrev: () -> Unit
) {
}
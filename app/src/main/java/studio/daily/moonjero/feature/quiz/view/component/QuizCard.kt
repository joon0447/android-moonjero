package studio.daily.moonjero.feature.quiz.view.component

import android.widget.Space
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizQuestion
import studio.daily.moonjero.feature.quiz.model.MultipleQuizUiState
import studio.daily.moonjero.feature.quiz.viewmodel.MultipleQuizViewModel
import studio.daily.moonjero.ui.theme.Blue80
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Gray60
import studio.daily.moonjero.ui.theme.Gray80
import studio.daily.moonjero.ui.theme.Gray90
import studio.daily.moonjero.ui.theme.Green60
import studio.daily.moonjero.ui.theme.Green80
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary
import studio.daily.moonjero.ui.theme.Red60
import studio.daily.moonjero.ui.theme.Red80

@Composable
fun QuizCard(
    currentQuestion: MultipleQuizQuestion,
    uiState: MultipleQuizUiState,
    quizViewModel: MultipleQuizViewModel,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = currentQuestion.question,
            fontFamily = Pretendard,
            fontSize = 18.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(20.dp))
        currentQuestion.options.forEachIndexed { index, option ->
            OptionItem(
                index = index,
                option = option,
                isSelected = uiState.selectedAnswer == index,
                isAnswerChecked = uiState.isAnswerChecked,
                correctAnswer = currentQuestion.answer,
                onSelect = { quizViewModel.selectAnswer(index) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun OptionItem(
    index: Int,
    option: String,
    isSelected: Boolean,
    isAnswerChecked: Boolean,
    correctAnswer: Int,
    onSelect: () -> Unit
) {
    val backgroundColor = when {
        isAnswerChecked && index == correctAnswer -> Green80
        isAnswerChecked && isSelected -> Red80
        isSelected -> Blue80
        else -> Gray90
    }

    val borderColor = when {
        isAnswerChecked && index == correctAnswer -> Green60
        isAnswerChecked && isSelected -> Red60
        isSelected -> Primary
        else -> Gray60
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!isAnswerChecked) onSelect()
              },
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 2.dp,
            color = borderColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${index + 1}.",
                fontFamily = Pretendard,
                fontSize = 16.sp,
                color = Color.Black,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = option,
                fontFamily = Pretendard,
                fontSize = 16.sp,
                color = Color.Black,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
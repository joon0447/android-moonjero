package studio.daily.moonjero.feature.quiz.view.component.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import studio.daily.moonjero.core.network.quiz.dto.ox.OxQuestion
import studio.daily.moonjero.feature.quiz.model.OxQuizUiState
import studio.daily.moonjero.ui.theme.Blue80
import studio.daily.moonjero.ui.theme.Gray90
import studio.daily.moonjero.ui.theme.Green60
import studio.daily.moonjero.ui.theme.Green80
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary
import studio.daily.moonjero.ui.theme.Red60
import studio.daily.moonjero.ui.theme.Red80

@Composable
fun OxQuizCard(
    currentQuestion: OxQuestion,
    uiState: OxQuizUiState,
    onAnswerSelect: (Boolean) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = currentQuestion.question,
            fontFamily = Pretendard,
            fontSize = 18.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            OxButton(
                text = "O",
                isTrue = true,
                isSelected = uiState.selectedAnswer == true,
                isAnswerChecked = uiState.isAnswerChecked,
                correctAnswer = currentQuestion.answer,
                onClick = { onAnswerSelect(true)},
                modifier = Modifier.weight(1f)
            )
            OxButton(
                text = "X",
                isTrue = false,
                isSelected = uiState.selectedAnswer == false,
                isAnswerChecked = uiState.isAnswerChecked,
                correctAnswer = currentQuestion.answer,
                onClick = { onAnswerSelect(false)},
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OxButton(
    text: String,
    isTrue: Boolean,
    isSelected: Boolean,
    isAnswerChecked: Boolean,
    correctAnswer: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when {
        isAnswerChecked && isTrue == correctAnswer -> Green80
        isAnswerChecked && isSelected -> Red80
        isSelected -> Blue80
        else -> Gray90
    }

    val borderColor = when {
        isAnswerChecked && isTrue == correctAnswer -> Green60
        isAnswerChecked && isSelected -> Red60
        isSelected -> Primary
        else -> Gray90
    }

    Card(
        modifier = modifier
            .height(160.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!isAnswerChecked) onClick()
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
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontFamily = Pretendard,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}
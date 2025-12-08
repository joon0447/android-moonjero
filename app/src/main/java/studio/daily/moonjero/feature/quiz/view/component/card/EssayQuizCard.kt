package studio.daily.moonjero.feature.quiz.view.component.card

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.core.network.quiz.dto.essay.EssayQuestion
import studio.daily.moonjero.feature.quiz.model.EssayQuizUiState
import studio.daily.moonjero.feature.quiz.viewmodel.EssayQuizViewModel
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Gray90
import studio.daily.moonjero.ui.theme.Pretendard

@Composable
fun EssayQuizCard(
    currentQuestion: EssayQuestion,
    uiState: EssayQuizUiState,
    onAnswerChange: (String) -> Unit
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
        Spacer(modifier = Modifier.height(20.dp))

        TextField(
            value = uiState.userAnswer,
            onValueChange = onAnswerChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 200.dp),
            enabled = !uiState.isAnswerChecked,
            placeholder = {
                Text(
                    text = stringResource(R.string.quiz_essay_input_field),
                    fontFamily = Pretendard,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Gray
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Gray90,
                unfocusedContainerColor = Gray90,
                disabledContainerColor = Gray90
            ),
            shape = RoundedCornerShape(12.dp),
            textStyle = TextStyle(
                fontFamily = Pretendard,
                fontSize = 14.sp,
                color =Gray
            )
        )
    }
}
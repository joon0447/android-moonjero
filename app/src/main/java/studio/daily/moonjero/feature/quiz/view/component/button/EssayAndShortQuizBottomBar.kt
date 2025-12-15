package studio.daily.moonjero.feature.quiz.view.component.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Gray60
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary

@Composable
fun EssayAndShortQuizBottomBar(
    isAnswerChecked: Boolean,
    userAnswer: String,
    isLastQuestion: Boolean,
    isFirstQuestion: Boolean,
    onCheckAnswer: () -> Unit,
    onNext: () -> Unit,
    onComplete: () -> Unit,
    onPrev: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if(!isFirstQuestion) {
                OutlinedButton(
                    onClick = onPrev,
                    modifier = Modifier
                        .weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Primary
                    ),
                    border = BorderStroke(2.dp, Primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.quiz_bottom_bar_prev),
                        fontFamily = Pretendard,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if(!isAnswerChecked) {
                Button(
                    onClick = onCheckAnswer,
                    modifier = Modifier
                        .weight(1f),
                    enabled = userAnswer.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        disabledContainerColor = Gray
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.quiz_bottom_bar_check),
                        fontFamily = Pretendard,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Button(
                    onClick = if (isLastQuestion) onComplete else onNext,
                    modifier = Modifier
                        .weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isLastQuestion) stringResource(R.string.quiz_bottom_bar_complete)
                        else stringResource(R.string.quiz_bottom_bar_next),
                        fontFamily = Pretendard,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
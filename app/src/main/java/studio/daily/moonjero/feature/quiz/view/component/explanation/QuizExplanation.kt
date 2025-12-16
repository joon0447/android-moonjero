package studio.daily.moonjero.feature.quiz.view.component.explanation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.ui.theme.Green60
import studio.daily.moonjero.ui.theme.Green80
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Red60
import studio.daily.moonjero.ui.theme.Red80

@Composable
fun QuizExplanation(
    answer: String? = null,
    explanation: String,
    isCorrect: Boolean
) {
    val background = if(isCorrect) Green80 else Red80
    val contentColor = if(isCorrect) Green60 else Red60

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = background
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if(isCorrect) Icons.Default.Done else Icons.Default.Close,
                    contentDescription = "correct",
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if(isCorrect) stringResource(R.string.quiz_explanation_correct)
                    else stringResource(R.string.quiz_explanation_wrong),
                    fontFamily = Pretendard,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            if(answer != null) {
                Text(
                    text = "정답 : $answer",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = Pretendard,
                    color = contentColor
                )
                Spacer(
                    modifier = Modifier.height(10.dp)
                )
            }
            Text(
                text = explanation,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = Pretendard,
                color = contentColor
            )
        }
    }
}
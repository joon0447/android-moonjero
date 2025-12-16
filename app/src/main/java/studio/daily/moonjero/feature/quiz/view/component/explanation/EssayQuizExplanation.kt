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
import kotlinx.coroutines.flow.merge
import studio.daily.moonjero.R
import studio.daily.moonjero.ui.theme.Green60
import studio.daily.moonjero.ui.theme.Green80
import studio.daily.moonjero.ui.theme.Pretendard

@Composable
fun EssayQuizExplanation(
    keywords: List<String>? = null,
    answer: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Green80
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
                    imageVector = Icons.Default.Done,
                    contentDescription = "correct",
                    tint = Green60,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.quiz_essay_answer),
                    fontFamily = Pretendard,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Green60
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            if(keywords != null) {
                val mergeKeywords = keywords.joinToString(",")
                Text(
                    text = "핵심 키워드 : $mergeKeywords",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = Pretendard,
                    color = Green60
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            Text(
                text = answer,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = Pretendard,
                color = Green60
            )
        }
    }
}
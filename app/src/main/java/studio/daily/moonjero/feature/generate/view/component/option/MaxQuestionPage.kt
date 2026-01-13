package studio.daily.moonjero.feature.generate.view.component.option

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Gray40
import studio.daily.moonjero.ui.theme.Gray80
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary

@Composable
fun MaxQuestionPage(
    maxQuestions: Int,
    onMaxQuestionsChanged: (Int) -> Unit,
    membership: String,
    isAdBoostUsed: Boolean = false,
    onAdBoostClick: () -> Unit = {}
) {
    val questions = listOf(10, 20, 30, 40, 50)
    val maxAllowedQuestions = getMaxAllowedQuestions(membership)

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = stringResource(R.string.quiz_generate_max_title),
            fontFamily = Pretendard,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Text(
            text = stringResource(R.string.quiz_generate_max_subtitle),
            fontFamily = Pretendard,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = Gray
        )
        Text(
            text = stringResource(R.string.quiz_generate_max_description),
            fontFamily = Pretendard,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFFFF9800)
        )

        questions.forEach { question ->
            val isLocked = if(question == 30 && isAdBoostUsed) {
                false
            } else {
                question > maxAllowedQuestions
            }
            MaxCard(
                title = question.toString(),
                isSelected = maxQuestions == question,
                isLocked = isLocked,
                maxQuestions = question,
                onClick = { onMaxQuestionsChanged(question) },
                onAdBoostClick = if (question == 30 && !isAdBoostUsed) onAdBoostClick else null
            )
        }
    }
}

@Composable
private fun MaxCard(
    title: String,
    isSelected: Boolean,
    isLocked: Boolean,
    maxQuestions: Int,
    onClick: () -> Unit,
    onAdBoostClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if(isLocked) Gray80 else Color.White)
            .border(
                width = 2.dp,
                color = if (isSelected) Primary else Color.LightGray,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(enabled = !isLocked) { onClick() }
            .padding(8.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if(!isLocked) Primary else Gray40)
                        .padding(16.dp)
                ) {
                    Text(
                        text = title,
                        fontFamily = Pretendard,
                        fontSize = 18.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "$title 문제",
                    fontFamily = Pretendard,
                    fontSize = 14.sp,
                    color = if(!isLocked) Color.Black else Gray40,
                    fontWeight = FontWeight.Bold
                )

                if (isLocked) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "잠김",
                        tint = Gray40,
                        modifier = Modifier.size(24.dp)
                    )

                    Text(
                        text = getMembershipDisplayName(maxQuestions),
                        fontFamily = Pretendard,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFF9800))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            if(onAdBoostClick != null && isLocked) {
                TextButton(
                    onClick = onAdBoostClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painter = painterResource(R.drawable.play_ad_slate),
                        contentDescription = "광고시청",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.quiz_generate_max_ad),
                        fontFamily = Pretendard,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        color = Primary,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

private fun getMaxAllowedQuestions(membership: String): Int {
    return when (membership.lowercase()) {
        "free" -> 20
        "lite" -> 30
        "plus" -> 40
        "pro" -> 50
        else -> 20
    }
}

private fun getMembershipDisplayName(maxCount: Int): String {
    return when(maxCount) {
        10, 20 -> "FREE"
        30 -> "LITE"
        40 -> "PLUS"
        50 -> "PRO"
        else -> "FREE"
    }
}
package studio.daily.moonjero.feature.generate.view.component.option

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import studio.daily.moonjero.core.constants.Constants
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary

@Composable
fun QuestionDiffPage(
    selectedDifficulty: String,
    onDifficultySelected: (String) -> Unit
) {
    val diffs = listOf(
        Triple(
            Constants.QuizConstants.DIFFICULTIES[0],
            "기본 개념과 단순한 적용 문제",
            R.drawable.easy
        ),
        Triple(
            Constants.QuizConstants.DIFFICULTIES[1],
            "응용 문제와 중간 수준의 사고력 요구",
            R.drawable.normal
        ),
        Triple(
            Constants.QuizConstants.DIFFICULTIES[2],
            "복합적 사고와 심화 분석이 필요한 문제",
            R.drawable.hard
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = stringResource(R.string.quiz_generate_diff_title),
            fontFamily = Pretendard,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Text(
            text = stringResource(R.string.quiz_generate_diff_subtitle),
            fontFamily = Pretendard,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = Gray
        )
        Spacer(modifier = Modifier.height(40.dp))

        diffs.forEach { (diff, description, icon) ->
            DiffCard(
                title = diff,
                description = description,
                isSelected = selectedDifficulty == diff,
                icon = icon,
                onClick = { onDifficultySelected(diff) }
            )
        }
    }
}

@Composable
private fun DiffCard(
    title: String,
    description: String = "",
    isSelected: Boolean,
    @DrawableRes icon: Int,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(
                width = 2.dp,
                color = if (isSelected) Primary else Color.LightGray,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = title,
                modifier = Modifier.size(30.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    fontFamily = Pretendard,
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    fontFamily = Pretendard,
                    fontSize = 12.sp,
                    color = Gray,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}
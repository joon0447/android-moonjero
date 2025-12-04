package studio.daily.moonjero.feature.generate.view.component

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
fun QuestionTypePage(
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.quiz_generate_type_title),
            fontFamily = Pretendard,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Text(
            text = stringResource(R.string.quiz_generate_type_subtitle),
            fontFamily = Pretendard,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = Gray
        )
        Spacer(modifier = Modifier.height(40.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val types = listOf(
                Triple(
                    Constants.QuizConstants.QUESTION_TYPES[0],
                    "4개 선택지",
                    R.drawable.multiple
                ),
                Triple(
                    Constants.QuizConstants.QUESTION_TYPES[1],
                    "간단한 답안",
                    R.drawable.resource_short
                ),
                Triple(
                    Constants.QuizConstants.QUESTION_TYPES[2],
                    "참/거짓 판단",
                    R.drawable.ox
                ),
                Triple(
                    Constants.QuizConstants.QUESTION_TYPES[3],
                    "상세한 설명",
                    R.drawable.description
                ),
            )

            types.chunked(2).forEach { rowTypes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowTypes.forEach { (title, description, icon) ->
                        TypeCard(
                            title = title,
                            description = description,
                            isSelected = selectedType == title,
                            icon = icon,
                            onClick = { onTypeSelected(title) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TypeCard(
    title: String,
    description: String = "",
    isSelected: Boolean,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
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
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = "title",
                modifier = Modifier.size(40.dp)
            )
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
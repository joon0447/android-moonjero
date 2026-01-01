package studio.daily.moonjero.feature.home.view.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary

@Composable
fun HomeHeader(
    userEmail: String,
    credit: Int,
    onQuestionClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = stringResource(R.string.home_header_greet),
            fontSize = 16.sp,
            fontFamily = Pretendard,
            fontWeight = FontWeight.Normal,
            color = Gray
        )
        Text(
            text = "$userEmail 님!",
            fontSize = 20.sp,
            fontFamily = Pretendard,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(15.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.home_header_credit),
                fontSize = 20.sp,
                fontFamily = Pretendard,
                fontWeight = FontWeight.Bold,
                color = Gray
            )
            Spacer(modifier = Modifier.width(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.credit_icon),
                    contentDescription = "credit",
                    modifier = Modifier.size(35.dp)
                )
                Text(
                    text = "${credit}개",
                    fontFamily = Pretendard,
                    fontSize = 20.sp,
                    color = Primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(R.drawable.question),
                    contentDescription = "question",
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable {
                            onQuestionClick()
                        }
                )
            }
        }
    }
}

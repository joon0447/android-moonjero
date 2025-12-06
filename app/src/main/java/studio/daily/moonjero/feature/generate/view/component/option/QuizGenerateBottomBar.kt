package studio.daily.moonjero.feature.generate.view.component.option


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary

@Composable
fun QuizGenerateBottomBar(
    currentPage: Int,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    isLoading: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(24.dp)
            .navigationBarsPadding() ,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (currentPage > 0) {
            Button(
                onClick = onPreviousClick,
                modifier = Modifier.weight(0.5f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.LightGray
                ),
                enabled = !isLoading,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.quiz_generate_previous),
                    fontFamily = Pretendard,
                    fontSize = 16.sp,
                    color = Color.Black
                )
            }
        }

        Button(
            onClick = onNextClick,
            modifier = Modifier.weight(1f),
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            if(isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("생성 중..")
            } else {
                Text(
                    text = if(currentPage ==2) stringResource(R.string.quiz_generate_button)
                        else stringResource(R.string.quiz_generate_next),
                    fontFamily = Pretendard,
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
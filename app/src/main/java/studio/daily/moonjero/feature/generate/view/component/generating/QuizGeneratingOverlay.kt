package studio.daily.moonjero.feature.generate.view.component.generating

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import studio.daily.moonjero.R
import studio.daily.moonjero.feature.generate.model.QuizGenerateUiState
import studio.daily.moonjero.feature.generate.model.TextExtractionUiState
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Pretendard

@Composable
fun QuizGeneratingOverlay(
    textExtractionUiState: TextExtractionUiState,
    quizUiState: QuizGenerateUiState,
    modifier: Modifier = Modifier
) {
    val isGenerating = textExtractionUiState.isLoading || quizUiState.isGenerating

    if(isGenerating) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.padding(32.dp)
            ) {
                val composition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(R.raw.quiz_generating)
                )

                val progress by animateLottieCompositionAsState(
                    composition = composition,
                    iterations = LottieConstants.IterateForever,
                    speed = 1.0f
                )

                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier.size(240.dp)
                )

                val (title, description) = when {
                    textExtractionUiState.isLoading -> {
                        stringResource(R.string.quiz_text_extract_title) to stringResource(R.string.quiz_text_extract_description)
                    }
                    quizUiState.isGenerating -> {
                        stringResource(R.string.quiz_generating_title) to stringResource(R.string.quiz_generating_description)
                    }
                    else -> {
                        stringResource(R.string.quiz_generating_title) to stringResource(R.string.quiz_generating_description)
                    }
                }

                Text(
                    text = title,
                    fontFamily = Pretendard,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                    textAlign = TextAlign.Center
                )


                Text(
                    text = description,
                    fontFamily = Pretendard,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                    color = Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
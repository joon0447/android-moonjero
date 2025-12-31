package studio.daily.moonjero.feature.record.view

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import studio.daily.moonjero.feature.record.view.component.RecordQuizGeneratingOverlay
import studio.daily.moonjero.feature.record.viewmodel.RecordQuizGenerateViewModel

@Composable
fun RecordQuizGeneratingScreen(
    navController: NavHostController,
    quizGenerateViewModel: RecordQuizGenerateViewModel
) {
    val uiState by quizGenerateViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        quizGenerateViewModel.startGenerating()
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            Log.d("RecordQuizGeneratingScreen", "생성 완료")
            quizGenerateViewModel.decreaseCredit()
            val route = when (uiState.questionType) {
                "객관식" -> "record/quiz/multiple"
                "OX" -> "record/quiz/ox"
                "단답식" -> "record/quiz/short"
                "서술형" -> "record/quiz/essay"
                else -> "home"
            }

            navController.navigate(route) {
                popUpTo("record_quiz_generating") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        RecordQuizGeneratingOverlay(
            uiState = uiState,
            modifier = Modifier.fillMaxSize()
        )
    }
}
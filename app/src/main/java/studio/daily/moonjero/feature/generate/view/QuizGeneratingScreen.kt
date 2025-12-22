package studio.daily.moonjero.feature.generate.view

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import studio.daily.moonjero.feature.generate.view.component.generating.GenerateErrorDialog
import studio.daily.moonjero.feature.generate.view.component.generating.QuizGeneratingOverlay
import studio.daily.moonjero.feature.generate.viewmodel.QuizGenerateViewModel
import studio.daily.moonjero.feature.generate.viewmodel.TextExtractionViewModel

@Composable
fun QuizGeneratingScreen(
    navController: NavHostController,
    quizGenerateViewModel: QuizGenerateViewModel,
    textExtractionViewModel: TextExtractionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val quizUiState by quizGenerateViewModel.uiState.collectAsState()
    val textExtractionUiState by textExtractionViewModel.uiState.collectAsState()
    var showErrorDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        Log.d("QuizGeneratingScreen", "Screen entered")
        Log.d("QuizGeneratingScreen", "fileInfo: ${quizUiState.fileInfo}")
    }


    // 1단계 - 텍스트 추출
    LaunchedEffect(quizUiState.fileInfo) {
        quizUiState.fileInfo?.let { fileInfo ->
            textExtractionViewModel.extractTextFromFile(context, fileInfo)
        }
    }

    // 2단계 - 문제 생성
    LaunchedEffect(textExtractionUiState.extractedText) {
        textExtractionUiState.extractedText?.let { extractedText ->
            quizGenerateViewModel.startGenerating(extractedText)
        }
    }

    // 에러 처리
    LaunchedEffect(quizUiState.error) {
        if (quizUiState.error != null) {
            showErrorDialog = true
        }
    }

    //3단계 - 화면 이동
    LaunchedEffect(quizUiState.isSuccess) {
        if (quizUiState.isSuccess) {
            Log.d("QuizGeneratingScreen", "생성 완료")
            val route = when (quizUiState.questionType) {
                "객관식" -> "quiz/multiple"
                "OX" -> "quiz/ox"
                "단답식" -> "quiz/short"
                "서술형" -> "quiz/essay"
                else -> "home"
            }
            quizGenerateViewModel.decreaseCredit()
            navController.navigate(route) {
                popUpTo("quiz_generating") { inclusive = true }
            }
        }
    }

    if (showErrorDialog) {
        GenerateErrorDialog(
            onConfirm = {
                showErrorDialog = false
                navController.navigate("home") {
                    popUpTo("home") { inclusive = true }
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        QuizGeneratingOverlay(
            textExtractionUiState = textExtractionUiState,
            quizUiState = quizUiState,
            modifier = Modifier.fillMaxSize()
        )
    }
}
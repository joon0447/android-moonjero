package studio.daily.moonjero.feature.quiz.view

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.MutableStateFlow
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizResponse
import studio.daily.moonjero.feature.generate.view.component.option.QuizGenerateHeader
import studio.daily.moonjero.feature.generate.viewmodel.QuizGenerateViewModel
import studio.daily.moonjero.feature.quiz.view.component.QuizAppBar
import studio.daily.moonjero.feature.quiz.view.component.QuizCard
import studio.daily.moonjero.feature.quiz.view.component.QuizHeader
import studio.daily.moonjero.feature.quiz.viewmodel.MultipleQuizViewModel

@Composable
fun MultipleQuizScreen(
    navController: NavHostController,
    viewModel: QuizGenerateViewModel,
    quizViewModel: MultipleQuizViewModel = hiltViewModel()
) {
    val quizData by viewModel.multipleQuizData.collectAsState()
    val uiState by quizViewModel.uiState.collectAsState()
    val fileState by viewModel.uiState.collectAsState()

    val currentQuizData by quizViewModel.quizData.collectAsState()

    LaunchedEffect(quizData) {
        quizData?.let { data ->
            Log.d("MultipleQuizScreen", "quizData updated: $data")
            quizViewModel.setQuizData(data) }
    }

    val currentQuestion = currentQuizData?.questions?.getOrNull(uiState.currentQuestionIndex)
    Log.d("MultipleQuizScreen", "currentQuestion: $currentQuestion")
    Scaffold(
        topBar = {
            QuizAppBar(
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            QuizHeader(fileState.fileInfo)
            Spacer(modifier = Modifier.height(32.dp))
            if(currentQuestion != null) {
                QuizCard(
                    currentQuestion = currentQuestion,
                    uiState = uiState,
                    quizViewModel = quizViewModel,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MultipleQuizScreenPreview() {
    Scaffold(
        topBar = {
            QuizAppBar(
                onBackClick = {

                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Text("Hello Preview")
        }
    }
}


package studio.daily.moonjero.feature.quiz.view.generate

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import studio.daily.moonjero.feature.generate.viewmodel.QuizGenerateViewModel
import studio.daily.moonjero.feature.quiz.view.component.QuizAppBar
import studio.daily.moonjero.feature.quiz.view.component.QuizHeader
import studio.daily.moonjero.feature.quiz.view.component.button.MultipleQuizBottomBar
import studio.daily.moonjero.feature.quiz.view.component.card.MultipleQuizCard
import studio.daily.moonjero.feature.quiz.view.component.explanation.QuizExplanation
import studio.daily.moonjero.feature.quiz.view.component.QuizProgressIndicator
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
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val currentQuizData by quizViewModel.quizData.collectAsState()

    LaunchedEffect(quizData) {
        quizData?.let { data ->
            Log.d("MultipleQuizScreen", "quizData updated: $data")
            quizViewModel.setQuizData(data)
        }
    }

    val currentQuestion = currentQuizData?.questions?.getOrNull(uiState.currentQuestionIndex)
    Log.d("MultipleQuizScreen", "currentQuestion: $currentQuestion")
    Scaffold(
        topBar = {
            QuizAppBar(
                onBackClick = {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        },
        bottomBar = {
            MultipleQuizBottomBar(
                isAnswerChecked = uiState.isAnswerChecked,
                selectedAnswer = uiState.selectedAnswer,
                isLastQuestion = quizViewModel.isLastQuestion(),
                isFirstQuestion = uiState.currentQuestionIndex == 0,
                onCheckAnswer = {
                    quizViewModel.checkAnswer()
                    coroutineScope.launch {
                        delay(50)
                        scrollState.animateScrollTo(scrollState.maxValue)
                    }
                },
                onNext = { quizViewModel.nextQuestion() },
                onComplete = {
                    navController.navigate("home") {
                        popUpTo("quiz_generate") { inclusive = true }
                    }
                },
                onPrev = { quizViewModel.previousQuestion() }
            )
        },
        modifier = Modifier
            .navigationBarsPadding()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            QuizHeader(
                fileInfo = fileState.fileInfo
            )
            Spacer(modifier = Modifier.height(32.dp))
            QuizProgressIndicator(
                currentQuestion = uiState.currentQuestionIndex + 1,
                totalQuestions = quizViewModel.getTotalQuestions()
            )
            Spacer(modifier = Modifier.height(24.dp))
            if (currentQuestion != null) {
                MultipleQuizCard(
                    currentQuestion = currentQuestion,
                    uiState = uiState,
                    quizViewModel = quizViewModel,
                )
                if (uiState.isAnswerChecked) {
                    Spacer(modifier = Modifier.height(32.dp))
                    QuizExplanation(
                        explanation = currentQuestion.explanation,
                        isCorrect = uiState.isCorrect
                    )
                }
            }
        }
    }
}

package studio.daily.moonjero.feature.quiz.view.generate

import android.util.Log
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import studio.daily.moonjero.feature.generate.viewmodel.QuizGenerateViewModel
import studio.daily.moonjero.feature.quiz.view.component.QuizAppBar
import studio.daily.moonjero.feature.quiz.view.component.QuizHeader
import studio.daily.moonjero.feature.quiz.view.component.QuizProgressIndicator
import studio.daily.moonjero.feature.quiz.view.component.button.EssayAndShortQuizBottomBar
import studio.daily.moonjero.feature.quiz.view.component.card.EssayQuizCard
import studio.daily.moonjero.feature.quiz.view.component.explanation.EssayQuizExplanation
import studio.daily.moonjero.feature.quiz.viewmodel.EssayQuizViewModel

@Composable
fun EssayQuizScreen(
    navController: NavHostController,
    viewModel: QuizGenerateViewModel,
    quizViewModel: EssayQuizViewModel = hiltViewModel()
) {
    val quizData by viewModel.essayQuizData.collectAsState()
    val uiState by quizViewModel.uiState.collectAsState()
    val fileState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val currentQuizData by quizViewModel.quizData.collectAsState()

    LaunchedEffect(quizData) {
        quizData?.let { data ->
            quizViewModel.setQuizData(data)
        }
    }

    val currentQuestion = currentQuizData?.questions?.getOrNull(uiState.currentQuestionIndex)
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
            EssayAndShortQuizBottomBar(
                isAnswerChecked = uiState.isAnswerChecked,
                userAnswer = uiState.userAnswer,
                isLastQuestion = quizViewModel.isLastQuestion(),
                isFirstQuestion = uiState.currentQuestionIndex == 0,
                onCheckAnswer = {
                    Log.d("EssayScreen", "정답 확인")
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
        modifier = Modifier.navigationBarsPadding()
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
            QuizHeader(fileState.fileInfo)
            Spacer(modifier = Modifier.height(32.dp))
            QuizProgressIndicator(
                currentQuestion = uiState.currentQuestionIndex + 1,
                totalQuestions = quizViewModel.getTotalQuestions()
            )
            Spacer(modifier = Modifier.height(24.dp))
            if (currentQuestion != null) {
                EssayQuizCard(
                    currentQuestion = currentQuestion,
                    uiState = uiState,
                    onAnswerChange = { answer ->
                        quizViewModel.updateAnswer(answer)
                    }
                )
                if (uiState.isAnswerChecked) {
                    Spacer(modifier = Modifier.height(32.dp))
                    EssayQuizExplanation(
                        keywords = currentQuestion.keywords,
                        answer = currentQuestion.answer
                    )
                }
            }
        }
    }
}
package studio.daily.moonjero.feature.quiz.view.record

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import studio.daily.moonjero.feature.record.viewmodel.RecordQuizGenerateViewModel

@Composable
fun RecordEssayScreen(
    navController: NavHostController,
    viewModel: RecordQuizGenerateViewModel,
    quizViewModel: EssayQuizViewModel = hiltViewModel()
) {
    val quizData by viewModel.essayQuizData.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val quizUiState by quizViewModel.uiState.collectAsState()
    val currentQuizData by quizViewModel.quizData.collectAsState()
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(quizData) {
        quizData?.let { data ->
            quizViewModel.setQuizData(data)
        }
    }

    val currentQuestion = currentQuizData?.questions?.getOrNull(quizUiState.currentQuestionIndex)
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
                isAnswerChecked = quizUiState.isAnswerChecked,
                userAnswer = quizUiState.userAnswer,
                isLastQuestion = quizViewModel.isLastQuestion(),
                isFirstQuestion = quizUiState.currentQuestionIndex == 0,
                onCheckAnswer = {
                    Log.d("RecordEssayScreen", "정답 확인")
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
        }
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
            QuizHeader(record = uiState.record)
            Spacer(modifier = Modifier.height(32.dp))
            QuizProgressIndicator(
                currentQuestion = quizUiState.currentQuestionIndex + 1,
                totalQuestions = quizViewModel.getTotalQuestions()
            )
            Spacer(modifier = Modifier.height(24.dp))
            if (currentQuestion != null) {
                EssayQuizCard(
                    currentQuestion = currentQuestion,
                    uiState = quizUiState,
                    onAnswerChange = { answer ->
                        quizViewModel.updateAnswer(answer)
                    }
                )
                if (quizUiState.isAnswerChecked) {
                    Spacer(modifier = Modifier.height(32.dp))
                    EssayQuizExplanation(
                        answer = currentQuestion.answer
                    )
                }
            }
        }
    }
}
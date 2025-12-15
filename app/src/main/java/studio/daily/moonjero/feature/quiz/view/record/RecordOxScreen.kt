package studio.daily.moonjero.feature.quiz.view.record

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
import studio.daily.moonjero.feature.quiz.view.component.QuizAppBar
import studio.daily.moonjero.feature.quiz.view.component.QuizHeader
import studio.daily.moonjero.feature.quiz.view.component.QuizProgressIndicator
import studio.daily.moonjero.feature.quiz.view.component.button.OxQuizBottomBar
import studio.daily.moonjero.feature.quiz.view.component.card.OxQuizCard
import studio.daily.moonjero.feature.quiz.view.component.explanation.QuizExplanation
import studio.daily.moonjero.feature.quiz.viewmodel.OxQuizViewModel
import studio.daily.moonjero.feature.record.viewmodel.RecordQuizGenerateViewModel

@Composable
fun RecordOxScreen(
    navController: NavHostController,
    viewModel: RecordQuizGenerateViewModel,
    quizViewModel: OxQuizViewModel = hiltViewModel()
) {
    val quizData by viewModel.oxQuizData.collectAsState()
    val quizUiState by quizViewModel.uiState.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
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
            OxQuizBottomBar(
                isAnswerChecked = quizUiState.isAnswerChecked,
                selectedAnswer = quizUiState.selectedAnswer,
                isLastQuestion = quizViewModel.isLastQuestion(),
                isFirstQuestion = quizUiState.currentQuestionIndex == 0,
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
            QuizHeader(record = uiState.record)
            Spacer(modifier = Modifier.height(32.dp))
            QuizProgressIndicator(
                currentQuestion = quizUiState.currentQuestionIndex + 1,
                totalQuestions = quizViewModel.getTotalQuestions()
            )
            Spacer(modifier = Modifier.height(24.dp))
            if (currentQuestion != null) {
                OxQuizCard(
                    currentQuestion = currentQuestion,
                    uiState = quizUiState,
                    onAnswerSelect = { answer ->
                        quizViewModel.selectAnswer(answer)
                    }
                )
                if (quizUiState.isAnswerChecked) {
                    Spacer(modifier = Modifier.height(32.dp))
                    QuizExplanation(
                        explanation = currentQuestion.explanation,
                        isCorrect = quizUiState.isCorrect
                    )
                }
            }
        }
    }
}
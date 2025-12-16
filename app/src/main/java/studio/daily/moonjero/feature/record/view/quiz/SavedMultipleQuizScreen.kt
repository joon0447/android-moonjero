package studio.daily.moonjero.feature.record.view.quiz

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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import studio.daily.moonjero.core.datastore.model.QuizRecord
import studio.daily.moonjero.core.network.quiz.dto.multiple.MultipleQuizResponse
import studio.daily.moonjero.feature.quiz.view.component.QuizAppBar
import studio.daily.moonjero.feature.quiz.view.component.QuizHeader
import studio.daily.moonjero.feature.quiz.view.component.QuizProgressIndicator
import studio.daily.moonjero.feature.quiz.view.component.button.MultipleQuizBottomBar
import studio.daily.moonjero.feature.quiz.view.component.card.MultipleQuizCard
import studio.daily.moonjero.feature.quiz.view.component.explanation.QuizExplanation
import studio.daily.moonjero.feature.quiz.viewmodel.MultipleQuizViewModel

@Composable
fun SavedMultipleQuizScreen(
    navController: NavHostController,
    quizData: MultipleQuizResponse,
    quizRecord: QuizRecord,
    quizViewModel: MultipleQuizViewModel = hiltViewModel()
) {
    LaunchedEffect(quizData) {
        quizViewModel.setQuizData(quizData)
    }

    MultipleQuizContent(
        navController = navController,
        quizViewModel = quizViewModel,
        quizRecord = quizRecord
    )
}

@Composable
fun MultipleQuizContent(
    navController: NavHostController,
    quizViewModel: MultipleQuizViewModel,
    quizRecord: QuizRecord
) {
    val uiState by quizViewModel.uiState.collectAsState()
    val currentQuizData by quizViewModel.quizData.collectAsState()
    val currentQuestion = currentQuizData?.questions?.getOrNull(uiState.currentQuestionIndex)
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    BackHandler {
        navController.navigate("record") {
            popUpTo(0) { inclusive = true }
        }
    }

    Scaffold(
        topBar = {
            QuizAppBar(
                onBackClick = {
                    navController.navigate("record") {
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
                onNext = {
                    quizViewModel.nextQuestion()
                },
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
                quiz = quizRecord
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
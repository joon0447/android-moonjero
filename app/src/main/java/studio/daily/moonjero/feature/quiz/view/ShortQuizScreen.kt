package studio.daily.moonjero.feature.quiz.view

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import studio.daily.moonjero.feature.generate.viewmodel.QuizGenerateViewModel
import studio.daily.moonjero.feature.quiz.view.component.QuizAppBar
import studio.daily.moonjero.feature.quiz.view.component.QuizHeader
import studio.daily.moonjero.feature.quiz.view.component.QuizProgressIndicator
import studio.daily.moonjero.feature.quiz.view.component.button.EssayQuizBottomBar
import studio.daily.moonjero.feature.quiz.view.component.card.EssayQuizCard
import studio.daily.moonjero.feature.quiz.view.component.card.ShortQuizCard
import studio.daily.moonjero.feature.quiz.view.component.explanation.EssayQuizExplanation
import studio.daily.moonjero.feature.quiz.view.component.explanation.QuizExplanation
import studio.daily.moonjero.feature.quiz.viewmodel.EssayQuizViewModel
import studio.daily.moonjero.feature.quiz.viewmodel.ShortQuizViewModel

@Composable
fun ShortQuizScreen(
    navController: NavHostController,
    viewModel: QuizGenerateViewModel,
    quizViewModel: ShortQuizViewModel = hiltViewModel()
) {
    val quizData by viewModel.shortQuizData.collectAsState()
    val uiState by quizViewModel.uiState.collectAsState()
    val fileState by viewModel.uiState.collectAsState()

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
            EssayQuizBottomBar(
                isAnswerChecked = uiState.isAnswerChecked,
                userAnswer = uiState.userAnswer,
                isLastQuestion = quizViewModel.isLastQuestion(),
                isFirstQuestion = uiState.currentQuestionIndex == 0,
                onCheckAnswer = { quizViewModel.checkAnswer() },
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
                .verticalScroll(rememberScrollState())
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
                ShortQuizCard(
                    currentQuestion = currentQuestion,
                    uiState = uiState,
                    onAnswerChange = { answer ->
                        quizViewModel.updateAnswer(answer)
                    }
                )
                if(uiState.isAnswerChecked) {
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
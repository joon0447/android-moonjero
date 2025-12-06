package studio.daily.moonjero.feature.generate.view

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import kotlinx.coroutines.selects.select
import studio.daily.moonjero.R
import studio.daily.moonjero.feature.generate.view.component.CreditDialog
import studio.daily.moonjero.feature.generate.view.component.MaxQuestionPage
import studio.daily.moonjero.feature.generate.view.component.PageIndicator
import studio.daily.moonjero.feature.generate.view.component.QuestionDiffPage
import studio.daily.moonjero.feature.generate.view.component.QuestionTypePage
import studio.daily.moonjero.feature.generate.view.component.QuizGenerateAppBar
import studio.daily.moonjero.feature.generate.view.component.QuizGenerateBottomBar
import studio.daily.moonjero.feature.generate.view.component.QuizGenerateHeader
import studio.daily.moonjero.feature.generate.viewmodel.QuizGenerateViewModel
import studio.daily.moonjero.feature.home.model.FileInfo

@Composable
fun QuizGenerateScreen(
    navController: NavHostController,
    fileInfo: FileInfo?,
    viewModel: QuizGenerateViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val uiState by viewModel.uiState.collectAsState()
    val membership by viewModel.userMembership.collectAsStateWithLifecycle()
    val credit by viewModel.userCredit.collectAsStateWithLifecycle()

    var showCreditDialog by remember { mutableStateOf(false) }

    LaunchedEffect(fileInfo) {
        viewModel.setFileInfo(fileInfo)
    }

    // 퀴즈 생성 완료 시 실행
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            Toast.makeText(context, "퀴즈가 생성되었습니다!", Toast.LENGTH_SHORT).show()
            navController.navigate("quiz") {
                popUpTo("home") { inclusive = false }
            }
        }
    }

    uiState.error?.let { error ->
        LaunchedEffect(error) {
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
        }
    }

    if (showCreditDialog) {
        CreditDialog(
            viewModel = viewModel,
            onDismiss = { showCreditDialog = false },
            onAd = {
                activity?.let { act ->
                    viewModel.showRewardedAd(
                        activity = act,
                        onAdWatched = {
                            showCreditDialog = false
                            // TODO : 문제 생성 진행
                            //viewModel.generateQuiz()
                        },
                        onAdFailed = {
                            Toast.makeText(
                                context,
                                "광고를 불러오는 중입니다. 잠시만 기다려주세요..",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }
        )
    }

    Scaffold(
        topBar = {
            QuizGenerateAppBar(
                onBackClick = { navController.navigateUp() }
            )
        },
        bottomBar = {
            QuizGenerateBottomBar(
                currentPage = uiState.currentPage,
                onPreviousClick = { viewModel.previousPage() },
                onNextClick = {
                    if (uiState.currentPage == 2) {
                        if(credit <= 0) {
                            showCreditDialog = true
                        } else {
                            viewModel.generateQuiz()
                        }
                    } else {
                        viewModel.nextPage()
                    }
                },
                isLoading = uiState.isGenerating
            )
        },
        contentColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            QuizGenerateHeader(
                fileInfo = fileInfo
            )
            Spacer(modifier = Modifier.height(25.dp))
            PageIndicator(
                currentPage = uiState.currentPage,
                pageCount = 3
            )
            Spacer(modifier = Modifier.height(12.dp))
            when (uiState.currentPage) {
                0 -> QuestionTypePage(
                    selectedType = uiState.questionType,
                    onTypeSelected = { viewModel.setQuestionType(it) }
                )

                1 -> QuestionDiffPage(
                    selectedDifficulty = uiState.difficulty,
                    onDifficultySelected = { viewModel.setDifficulty(it) }
                )

                2 -> MaxQuestionPage(
                    maxQuestions = uiState.maxQuestion,
                    onMaxQuestionsChanged = { viewModel.setMaxQuestions(it) },
                    membership = membership
                )
            }
        }
    }
}
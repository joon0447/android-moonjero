package studio.daily.moonjero.feature.generate.view

import android.app.Activity
import android.widget.Toast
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import studio.daily.moonjero.feature.generate.view.component.option.CreditDialog
import studio.daily.moonjero.feature.generate.view.component.option.GenerateGuide
import studio.daily.moonjero.feature.generate.view.component.option.MaxQuestionPage
import studio.daily.moonjero.feature.generate.view.component.option.PageIndicator
import studio.daily.moonjero.feature.generate.view.component.option.QuestionDiffPage
import studio.daily.moonjero.feature.generate.view.component.option.QuestionTypePage
import studio.daily.moonjero.feature.generate.view.component.option.QuizGenerateAppBar
import studio.daily.moonjero.feature.generate.view.component.option.QuizGenerateBottomBar
import studio.daily.moonjero.feature.generate.view.component.option.QuizGenerateHeader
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
    val todayAdCount by viewModel.todayAdCount.collectAsStateWithLifecycle()
    var showCreditDialog by remember { mutableStateOf(false) }

    // 멤버십이 유료이지만 크레딧이 0이면 FREE로 처리
    val effectiveMembership = if (membership in listOf("lite", "plus", "pro") && credit <= 0) {
        "free"
    } else {
        membership
    }

    LaunchedEffect(fileInfo) {
        viewModel.setFileInfo(fileInfo)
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
            todayAdCount = todayAdCount,
            onAd = {
                activity?.let { act ->
                    viewModel.showRewardedAd(
                        activity = act,
                        onAdWatched = {
                            viewModel.recordAdCredit(
                                onSuccess = {
                                    showCreditDialog = false
                                    navController.navigate("quiz_generating")
                                },
                                onFailure = { error ->
                                    Toast.makeText(
                                        context,
                                        "광고 시청 기록 중 오류가 발생했습니다. 다시 시도해주세요.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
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

    if (uiState.generateGuide) {
        GenerateGuide(
            onConfirm = { viewModel.hideGenerateGuide() }
        )
    }

    Scaffold(
        topBar = {
            QuizGenerateAppBar(
                onBackClick = { navController.navigateUp() },
                onDialog = { viewModel.showGenerateGuide() }
            )
        },
        bottomBar = {
            QuizGenerateBottomBar(
                currentPage = uiState.currentPage,
                onPreviousClick = { viewModel.previousPage() },
                onNextClick = {
                    if (uiState.currentPage == 2) {
                        if (credit <= 0) {
                            showCreditDialog = true
                        } else {
                            navController.navigate("quiz_generating")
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
                    membership = effectiveMembership
                )
            }
        }
    }
}
package studio.daily.moonjero.feature.record.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import studio.daily.moonjero.feature.generate.view.component.option.QuizGenerateAppBar
import studio.daily.moonjero.feature.generate.view.component.option.QuizGenerateBottomBar
import studio.daily.moonjero.feature.generate.viewmodel.QuizGenerateViewModel
import studio.daily.moonjero.feature.record.view.component.GenerateHeader
import studio.daily.moonjero.feature.record.viewmodel.RecordQuizGenerateViewModel

@Composable
fun RecordQuizGenerateScreen(
    navController: NavHostController,
    viewModel: RecordQuizGenerateViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            QuizGenerateAppBar(
                onBackClick = { navController.navigateUp() }
            )
        },
        bottomBar = {
            QuizGenerateBottomBar(
                currentPage = uiState.currentPage,
                onPreviousClick = {
                    viewModel.previousPage()
                },
                onNextClick = {
                    viewModel.nextPage()
                },
                isLoading = uiState.isGenerating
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
            GenerateHeader(
                record = uiState.record
            )
        }
    }
}
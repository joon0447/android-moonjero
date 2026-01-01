package studio.daily.moonjero.feature.record.view

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import studio.daily.moonjero.R
import studio.daily.moonjero.feature.record.model.RecordTab
import studio.daily.moonjero.feature.record.view.component.FileSection
import studio.daily.moonjero.feature.record.view.component.QuizSection
import studio.daily.moonjero.feature.record.view.component.RecordHeader
import studio.daily.moonjero.feature.record.viewmodel.RecordViewModel
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Pretendard

@Composable
fun RecordScreen(
    navController: NavHostController,
    viewModel: RecordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val credit by viewModel.userCredit.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 80.dp, top = 20.dp)
    ) {
        RecordHeader(
            selectedFile = uiState.selectedTab == RecordTab.FILE,
            onFileClick = { viewModel.selectTab(RecordTab.FILE) },
            onQuizClick = { viewModel.selectTab(RecordTab.QUIZ) }
        )
        Spacer(modifier = Modifier.height(16.dp))

        if(uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        else if (uiState.error != null) {
            Text(
                text = uiState.error ?: "",
                color = Color.Red
            )
        }

        else if(uiState.selectedTab == RecordTab.FILE) {
            FileSection(
                navController = navController,
                uiState = uiState,
                viewModel = viewModel,
                credit = credit,
                context = context
            )
        }

        else if(uiState.selectedTab == RecordTab.QUIZ) {
            QuizSection(
                navController = navController,
                quizRecords = uiState.quizRecords,
                uiState = uiState,
                viewModel = viewModel
            )
        }
    }
}
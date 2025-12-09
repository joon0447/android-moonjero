package studio.daily.moonjero.feature.record.view

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import studio.daily.moonjero.feature.record.model.RecordTab
import studio.daily.moonjero.feature.record.view.component.RecordHeader
import studio.daily.moonjero.feature.record.viewmodel.RecordViewModel

@Composable
fun RecordScreen(
    viewModel: RecordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)

    ) {
        RecordHeader(
            selectedFile = uiState.selectedTab == RecordTab.FILE,
            onFileClick = { viewModel.selectTab(RecordTab.FILE) },
            onQuizClick = { viewModel.selectTab(RecordTab.QUIZ) }
        )
    }
}
package studio.daily.moonjero.feature.generate.view

import android.widget.Toast
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import studio.daily.moonjero.feature.generate.view.component.QuizGenerateAppBar
import studio.daily.moonjero.feature.generate.viewmodel.QuizGenerateViewModel
import studio.daily.moonjero.feature.home.model.FileInfo

@Composable
fun QuizGenerateScreen(
    navController: NavHostController,
    fileInfo: FileInfo?,
    viewModel: QuizGenerateViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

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

    Scaffold(
        topBar = {
            QuizGenerateAppBar(
                onBackClick = { navController.navigateUp() }
            )
        },
        contentColor = Color.White
    ) { innerPadding ->
        Text(text = "Test")
    }
}
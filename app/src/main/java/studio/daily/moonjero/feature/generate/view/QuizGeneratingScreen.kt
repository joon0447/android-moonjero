package studio.daily.moonjero.feature.generate.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import studio.daily.moonjero.feature.generate.view.component.generating.QuizGeneratingOverlay
import studio.daily.moonjero.feature.generate.viewmodel.QuizGenerateViewModel

@Composable
fun QuizGeneratingScreen(
    navController: NavHostController,
    viewModel: QuizGenerateViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.startGenerating()
    }

    LaunchedEffect(uiState.isSuccess) {
        if(uiState.isSuccess) {
            navController.navigate("quiz") {
                popUpTo("quiz_generating") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        QuizGeneratingOverlay(
            isGenerating = true,
            modifier = Modifier.fillMaxSize()
        )
    }
}